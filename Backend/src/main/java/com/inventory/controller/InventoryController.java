package com.inventory.controller;

import com.inventory.model.Order;
import com.inventory.model.Product;
import com.inventory.model.User;
import com.inventory.service.OrderService;
import com.inventory.service.ProductService;
import com.inventory.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Component
public class InventoryController {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @Autowired
    private OrderService orderService;

    private Scanner scanner = new Scanner(System.in);
    private User currentUser;

    public void showMainMenu() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("🏭 INVENTORY MANAGEMENT SYSTEM");
        System.out.println("=".repeat(50));
        
        if (currentUser == null) {
            showLoginMenu();
        } else {
            showInventoryMenu();
        }
    }

    private void showLoginMenu() {
        System.out.println("\n🔐 LOGIN MENU");
        System.out.println("-".repeat(20));
        System.out.println("1. 🔑 Login");
        System.out.println("2. 📝 Register");
        System.out.println("3. 🚪 Exit");
        System.out.println("-".repeat(20));
        System.out.print("Choose an option (1-3): ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1 -> handleLogin();
                case 2 -> handleRegister();
                case 3 -> {
                    System.out.println("\n👋 Thank you for using Inventory Management System!");
                    System.out.println("💻 Application will now exit...");
                    System.exit(0);
                }
                default -> {
                    System.out.println("❌ Invalid option. Please choose 1, 2, or 3.");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a number (1, 2, or 3).");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }

    private void showInventoryMenu() {
        System.out.println("\n👋 Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        System.out.println("\n📋 MAIN MENU");
        System.out.println("-".repeat(40));
        System.out.println("1. ➕ Add Product" + (currentUser.isAdmin() ? "" : " (Admin Only)"));
        System.out.println("2. 👀 View Products");
        System.out.println("3. ✏️  Update Product" + (currentUser.isAdmin() ? "" : " (Admin Only)"));
        System.out.println("4. ❌ Delete Product" + (currentUser.isAdmin() ? "" : " (Admin Only)"));
        System.out.println("5. 🛒 Place Order");
        System.out.println("6. ⚠️  View Low Stock Report" + (currentUser.isAdmin() ? "" : " (Admin Only)"));
        System.out.println("7. 📜 View Orders");
        System.out.println("8. 🚪 Logout");
        System.out.println("-".repeat(40));
        System.out.print("Choose an option (1-8): ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            switch (choice) {
                case 1 -> handleAddProduct();
                case 2 -> handleViewProducts();
                case 3 -> handleUpdateProduct();
                case 4 -> handleDeleteProduct();
                case 5 -> handlePlaceOrder();
                case 6 -> handleViewLowStockReport();
                case 7 -> handleViewOrders();
                case 8 -> handleLogout();
                default -> {
                    System.out.println("❌ Invalid option. Please choose 1-8.");
                    System.out.println("Press Enter to continue...");
                    scanner.nextLine();
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a number (1-8).");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }

    private void handleLogin() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        if (userService.authenticateUser(username, password)) {
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isPresent()) {
                currentUser = userOpt.get();
                System.out.println("✅ Login successful! Welcome, " + currentUser.getFullName());
                System.out.println("Press Enter to continue...");
                scanner.nextLine();
            }
        } else {
            System.out.println("❌ Invalid username or password.");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }

    private void handleRegister() {
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Full Name: ");
            String fullName = scanner.nextLine();
            System.out.print("Role (ADMIN/CUSTOMER) [default: CUSTOMER]: ");
            String roleStr = scanner.nextLine();
            
            User.Role role = User.Role.CUSTOMER;
            if (!roleStr.isEmpty()) {
                try {
                    role = User.Role.valueOf(roleStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid role. Using CUSTOMER as default.");
                }
            }
            
            User user = new User(username, password, email, fullName, role);
            userService.saveUser(user);
            System.out.println("✅ Registration successful! Please login.");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("❌ Registration failed: " + e.getMessage());
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }

    private void handleAddProduct() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            System.out.print("Product Name: ");
            String name = scanner.nextLine();
            System.out.print("Description: ");
            String description = scanner.nextLine();
            System.out.print("Price: ");
            BigDecimal price = new BigDecimal(scanner.nextLine());
            System.out.print("Quantity: ");
            Integer quantity = Integer.parseInt(scanner.nextLine());
            System.out.print("Category: ");
            String category = scanner.nextLine();
            
            Product product = new Product(name, description, price, quantity, category);
            productService.saveProduct(product);
            System.out.println("✅ Product added successfully!");
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        } catch (Exception e) {
            System.out.println("❌ Error adding product: " + e.getMessage());
            System.out.println("Press Enter to continue...");
            scanner.nextLine();
        }
    }

    private void handleViewProducts() {
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        
        System.out.println("\n=== PRODUCTS ===");
        System.out.printf("%-5s %-20s %-15s %-10s %-10s %-15s%n", 
                         "ID", "Name", "Category", "Price", "Quantity", "Status");
        System.out.println("-".repeat(80));
        
        products.forEach(product -> {
            String status = product.isLowStock() ? "LOW STOCK" : "IN STOCK";
            System.out.printf("%-5d %-20s %-15s $%-9.2f %-10d %-15s%n",
                             product.getId(), 
                             truncate(product.getName(), 20),
                             truncate(product.getCategory(), 15),
                             product.getPrice(),
                             product.getQuantity(),
                             status);
        });
    }

    private void handleUpdateProduct() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            System.out.print("Product ID to update: ");
            Long id = Long.parseLong(scanner.nextLine());
            
            Optional<Product> productOpt = productService.getProductById(id);
            if (productOpt.isEmpty()) {
                System.out.println("Product not found.");
                return;
            }
            
            Product existingProduct = productOpt.get();
            System.out.println("Current product: " + existingProduct);
            
            System.out.print("New Name [" + existingProduct.getName() + "]: ");
            String name = scanner.nextLine();
            if (name.isEmpty()) name = existingProduct.getName();
            
            System.out.print("New Description [" + existingProduct.getDescription() + "]: ");
            String description = scanner.nextLine();
            if (description.isEmpty()) description = existingProduct.getDescription();
            
            System.out.print("New Price [" + existingProduct.getPrice() + "]: ");
            String priceStr = scanner.nextLine();
            BigDecimal price = priceStr.isEmpty() ? existingProduct.getPrice() : new BigDecimal(priceStr);
            
            System.out.print("New Quantity [" + existingProduct.getQuantity() + "]: ");
            String quantityStr = scanner.nextLine();
            Integer quantity = quantityStr.isEmpty() ? existingProduct.getQuantity() : Integer.parseInt(quantityStr);
            
            System.out.print("New Category [" + existingProduct.getCategory() + "]: ");
            String category = scanner.nextLine();
            if (category.isEmpty()) category = existingProduct.getCategory();
            
            Product updatedProduct = new Product(name, description, price, quantity, category);
            productService.updateProduct(id, updatedProduct);
            System.out.println("Product updated successfully!");
        } catch (Exception e) {
            System.out.println("Error updating product: " + e.getMessage());
        }
    }

    private void handleDeleteProduct() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied. Admin privileges required.");
            return;
        }
        
        try {
            System.out.print("Product ID to delete: ");
            Long id = Long.parseLong(scanner.nextLine());
            
            Optional<Product> productOpt = productService.getProductById(id);
            if (productOpt.isEmpty()) {
                System.out.println("Product not found.");
                return;
            }
            
            System.out.print("Are you sure you want to delete this product? (y/N): ");
            String confirmation = scanner.nextLine();
            
            if ("y".equalsIgnoreCase(confirmation) || "yes".equalsIgnoreCase(confirmation)) {
                productService.deleteProduct(id);
                System.out.println("Product deleted successfully!");
            } else {
                System.out.println("Delete operation cancelled.");
            }
        } catch (Exception e) {
            System.out.println("Error deleting product: " + e.getMessage());
        }
    }

    private void handlePlaceOrder() {
        try {
            List<Product> availableProducts = productService.getAvailableProducts();
            if (availableProducts.isEmpty()) {
                System.out.println("No products available for order.");
                return;
            }
            
            System.out.println("\n=== AVAILABLE PRODUCTS ===");
            availableProducts.forEach(product -> {
                System.out.printf("ID: %d, Name: %s, Price: $%.2f, Available: %d%n",
                                 product.getId(), product.getName(), product.getPrice(), product.getQuantity());
            });
            
            System.out.print("Product ID to order: ");
            Long productId = Long.parseLong(scanner.nextLine());
            System.out.print("Quantity: ");
            Integer quantity = Integer.parseInt(scanner.nextLine());
            
            // Show option for concurrent order placement
            System.out.print("Place order asynchronously? (y/N): ");
            String async = scanner.nextLine();
            
            if ("y".equalsIgnoreCase(async)) {
                CompletableFuture<Order> future = orderService.placeOrderAsync(currentUser.getId(), productId, quantity);
                System.out.println("Order placed asynchronously. Processing...");
                
                try {
                    Order order = future.get(); // Wait for completion
                    System.out.println("Order placed successfully! Order ID: " + order.getId());
                } catch (InterruptedException | ExecutionException e) {
                    System.out.println("Error placing order: " + e.getMessage());
                }
            } else {
                Order order = orderService.placeOrder(currentUser.getId(), productId, quantity);
                System.out.println("Order placed successfully! Order ID: " + order.getId());
            }
        } catch (Exception e) {
            System.out.println("Error placing order: " + e.getMessage());
        }
    }

    private void handleViewLowStockReport() {
        if (!currentUser.isAdmin()) {
            System.out.println("Access denied. Admin privileges required.");
            return;
        }
        
        List<Product> lowStockProducts = productService.getLowStockProducts();
        if (lowStockProducts.isEmpty()) {
            System.out.println("No low stock products found.");
            return;
        }
        
        System.out.println("\n=== LOW STOCK REPORT ===");
        System.out.printf("%-5s %-20s %-15s %-10s %-10s%n", 
                         "ID", "Name", "Category", "Price", "Quantity");
        System.out.println("-".repeat(70));
        
        lowStockProducts.forEach(product -> {
            System.out.printf("%-5d %-20s %-15s $%-9.2f %-10d%n",
                             product.getId(),
                             truncate(product.getName(), 20),
                             truncate(product.getCategory(), 15),
                             product.getPrice(),
                             product.getQuantity());
        });
        
        System.out.println("\nTotal low stock products: " + lowStockProducts.size());
    }

    private void handleViewOrders() {
        List<Order> orders;
        
        if (currentUser.isAdmin()) {
            System.out.print("View all orders (a) or your orders (u)? [a/u]: ");
            String choice = scanner.nextLine();
            
            if ("u".equalsIgnoreCase(choice)) {
                orders = orderService.getOrdersByUser(currentUser.getId());
            } else {
                orders = orderService.getRecentOrders();
            }
        } else {
            orders = orderService.getOrdersByUser(currentUser.getId());
        }
        
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        
        System.out.println("\n=== ORDERS ===");
        System.out.printf("%-5s %-15s %-20s %-10s %-12s %-15s%n", 
                         "ID", "Customer", "Product", "Quantity", "Total", "Status");
        System.out.println("-".repeat(85));
        
        orders.forEach(order -> {
            System.out.printf("%-5d %-15s %-20s %-10d $%-11.2f %-15s%n",
                             order.getId(),
                             truncate(order.getUser().getUsername(), 15),
                             truncate(order.getProduct().getName(), 20),
                             order.getQuantity(),
                             order.getTotalPrice(),
                             order.getStatus());
        });
    }

    private void handleLogout() {
        currentUser = null;
        System.out.println("✅ Logged out successfully!");
        System.out.println("Press Enter to continue...");
        scanner.nextLine();
    }

    private String truncate(String str, int length) {
        if (str == null) return "";
        return str.length() > length ? str.substring(0, length - 3) + "..." : str;
    }
}
