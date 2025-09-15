package com.inventory.service;

import com.inventory.model.Order;
import com.inventory.model.Product;
import com.inventory.model.User;
import com.inventory.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order saveOrder(Order order) {
        validateOrder(order);
        order.calculateTotalPrice();
        return orderRepository.save(order);
    }

    public Order placeOrder(Long userId, Long productId, Integer quantity) {
        Optional<User> userOpt = userService.getUserById(userId);
        Optional<Product> productOpt = productService.getProductById(productId);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found with id: " + userId);
        }
        if (productOpt.isEmpty()) {
            throw new RuntimeException("Product not found with id: " + productId);
        }

        User user = userOpt.get();
        Product product = productOpt.get();

        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock. Available: " + product.getQuantity() + ", Required: " + quantity);
        }

        // Create order
        Order order = new Order(user, product, quantity, product.getPrice());
        order.setStatus(Order.OrderStatus.PENDING);

        // Reduce product quantity
        productService.reduceProductQuantity(productId, quantity);

        // Save order
        Order savedOrder = orderRepository.save(order);

        // Generate receipt asynchronously
        generateOrderReceiptAsync(savedOrder);

        return savedOrder;
    }

    // Concurrency: Asynchronous order processing
    public CompletableFuture<Order> placeOrderAsync(Long userId, Long productId, Integer quantity) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return placeOrder(userId, productId, quantity);
            } catch (Exception e) {
                throw new RuntimeException("Failed to place order: " + e.getMessage(), e);
            }
        }, executorService);
    }

    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            return orderRepository.save(order);
        } else {
            throw new RuntimeException("Order not found with id: " + orderId);
        }
    }

    public void cancelOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            if (order.getStatus() == Order.OrderStatus.PENDING) {
                // Restore product quantity
                Product product = order.getProduct();
                product.setQuantity(product.getQuantity() + order.getQuantity());
                productService.saveProduct(product);
                
                // Update order status
                order.setStatus(Order.OrderStatus.CANCELLED);
                orderRepository.save(order);
            } else {
                throw new RuntimeException("Cannot cancel order with status: " + order.getStatus());
            }
        } else {
            throw new RuntimeException("Order not found with id: " + orderId);
        }
    }

    public List<Order> getOrdersByUser(Long userId) {
        Optional<User> userOpt = userService.getUserById(userId);
        if (userOpt.isPresent()) {
            return orderRepository.findByUser(userOpt.get());
        }
        return List.of();
    }

    public List<Order> getOrdersByProduct(Long productId) {
        Optional<Product> productOpt = productService.getProductById(productId);
        if (productOpt.isPresent()) {
            return orderRepository.findByProduct(productOpt.get());
        }
        return List.of();
    }

    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public List<Order> getOrdersBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findOrdersBetweenDates(startDate, endDate);
    }

    public List<Order> getRecentOrders() {
        return orderRepository.findAllOrdersOrderByDateDesc();
    }

    // Functional Programming: Using Streams and Lambdas
    public List<Order> getPendingOrders() {
        return getAllOrders().stream()
                .filter(order -> order.getStatus() == Order.OrderStatus.PENDING)
                .sorted((o1, o2) -> o2.getOrderDate().compareTo(o1.getOrderDate()))
                .collect(Collectors.toList());
    }

    public List<Order> getHighValueOrders(double threshold) {
        return getAllOrders().stream()
                .filter(order -> order.getTotalPrice().doubleValue() > threshold)
                .sorted((o1, o2) -> o2.getTotalPrice().compareTo(o1.getTotalPrice()))
                .collect(Collectors.toList());
    }

    public double getTotalRevenue() {
        Double revenue = orderRepository.getTotalRevenue();
        return revenue != null ? revenue : 0.0;
    }

    public long getOrderCount() {
        return orderRepository.count();
    }

    public long getOrderCountByStatus(Order.OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    // I/O: Write order receipts to file
    public void generateOrderReceipt(Order order) {
        String fileName = "receipt_order_" + order.getId() + "_" + 
                         LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("=== ORDER RECEIPT ===\n");
            writer.write("Order ID: " + order.getId() + "\n");
            writer.write("Date: " + order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n");
            writer.write("Customer: " + order.getUser().getFullName() + " (" + order.getUser().getUsername() + ")\n");
            writer.write("Email: " + order.getUser().getEmail() + "\n");
            writer.write("\n--- ORDER DETAILS ---\n");
            writer.write("Product: " + order.getProduct().getName() + "\n");
            writer.write("Category: " + order.getProduct().getCategory() + "\n");
            writer.write("Unit Price: $" + order.getUnitPrice() + "\n");
            writer.write("Quantity: " + order.getQuantity() + "\n");
            writer.write("Total Price: $" + order.getTotalPrice() + "\n");
            writer.write("Status: " + order.getStatus() + "\n");
            writer.write("\n--- THANK YOU FOR YOUR ORDER ---\n");
            
            System.out.println("Receipt generated: " + fileName);
        } catch (IOException e) {
            System.err.println("Error generating receipt: " + e.getMessage());
        }
    }

    // Asynchronous receipt generation
    private void generateOrderReceiptAsync(Order order) {
        CompletableFuture.runAsync(() -> generateOrderReceipt(order), executorService);
    }

    private void validateOrder(Order order) {
        if (order.getUser() == null) {
            throw new IllegalArgumentException("Order must have a user");
        }
        if (order.getProduct() == null) {
            throw new IllegalArgumentException("Order must have a product");
        }
        if (order.getQuantity() == null || order.getQuantity() <= 0) {
            throw new IllegalArgumentException("Order quantity must be greater than zero");
        }
        if (order.getUnitPrice() == null || order.getUnitPrice().doubleValue() <= 0) {
            throw new IllegalArgumentException("Order unit price must be greater than zero");
        }
    }

    public void shutdown() {
        executorService.shutdown();
    }
}
