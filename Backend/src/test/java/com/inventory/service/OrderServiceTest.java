package com.inventory.service;

import com.inventory.model.Order;
import com.inventory.model.Product;
import com.inventory.model.User;
import com.inventory.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductService productService;

    @Mock
    private UserService userService;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setFullName("Test User");
        testUser.setRole(User.Role.CUSTOMER);

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setQuantity(50);
        testProduct.setCategory("Electronics");

        testOrder = new Order();
        testOrder.setId(1L);
        testOrder.setUser(testUser);
        testOrder.setProduct(testProduct);
        testOrder.setQuantity(2);
        testOrder.setUnitPrice(new BigDecimal("99.99"));
        testOrder.setTotalPrice(new BigDecimal("199.98"));
        testOrder.setStatus(Order.OrderStatus.PENDING);
        testOrder.setOrderDate(LocalDateTime.now());
    }

    @Test
    void testGetAllOrders() {
        // Given
        List<Order> orders = Arrays.asList(testOrder);
        when(orderRepository.findAll()).thenReturn(orders);

        // When
        List<Order> result = orderService.getAllOrders();

        // Then
        assertEquals(1, result.size());
        assertEquals(testOrder.getId(), result.get(0).getId());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void testGetOrderById() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // When
        Optional<Order> result = orderService.getOrderById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testOrder.getId(), result.get().getId());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void testSaveOrder() {
        // Given
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // When
        Order result = orderService.saveOrder(testOrder);

        // Then
        assertNotNull(result);
        assertEquals(testOrder.getId(), result.getId());
        verify(orderRepository, times(1)).save(testOrder);
    }

    @Test
    void testPlaceOrder() {
        // Given
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));
        when(productService.getProductById(1L)).thenReturn(Optional.of(testProduct));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(productService.reduceProductQuantity(anyLong(), anyInt())).thenReturn(true);

        // When
        Order result = orderService.placeOrder(1L, 1L, 2);

        // Then
        assertNotNull(result);
        verify(userService, times(1)).getUserById(1L);
        verify(productService, times(1)).getProductById(1L);
        verify(productService, times(1)).reduceProductQuantity(1L, 2);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testPlaceOrderUserNotFound() {
        // Given
        when(userService.getUserById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            orderService.placeOrder(999L, 1L, 2);
        });
    }

    @Test
    void testPlaceOrderProductNotFound() {
        // Given
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));
        when(productService.getProductById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            orderService.placeOrder(1L, 999L, 2);
        });
    }

    @Test
    void testPlaceOrderInsufficientStock() {
        // Given
        testProduct.setQuantity(1); // Less than required
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));
        when(productService.getProductById(1L)).thenReturn(Optional.of(testProduct));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            orderService.placeOrder(1L, 1L, 2);
        });
    }

    @Test
    void testUpdateOrderStatus() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // When
        Order result = orderService.updateOrderStatus(1L, Order.OrderStatus.CONFIRMED);

        // Then
        assertNotNull(result);
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testUpdateOrderStatusNotFound() {
        // Given
        when(orderRepository.findById(anyLong())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            orderService.updateOrderStatus(999L, Order.OrderStatus.CONFIRMED);
        });
    }

    @Test
    void testCancelOrder() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(productService.saveProduct(any(Product.class))).thenReturn(testProduct);

        // When
        orderService.cancelOrder(1L);

        // Then
        verify(orderRepository, times(1)).findById(1L);
        verify(productService, times(1)).saveProduct(any(Product.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testCancelOrderNotPending() {
        // Given
        testOrder.setStatus(Order.OrderStatus.CONFIRMED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            orderService.cancelOrder(1L);
        });
    }

    @Test
    void testGetOrdersByUser() {
        // Given
        List<Order> orders = Arrays.asList(testOrder);
        when(userService.getUserById(1L)).thenReturn(Optional.of(testUser));
        when(orderRepository.findByUser(testUser)).thenReturn(orders);

        // When
        List<Order> result = orderService.getOrdersByUser(1L);

        // Then
        assertEquals(1, result.size());
        assertEquals(testOrder.getId(), result.get(0).getId());
        verify(orderRepository, times(1)).findByUser(testUser);
    }

    @Test
    void testGetOrdersByStatus() {
        // Given
        List<Order> orders = Arrays.asList(testOrder);
        when(orderRepository.findByStatus(Order.OrderStatus.PENDING)).thenReturn(orders);

        // When
        List<Order> result = orderService.getOrdersByStatus(Order.OrderStatus.PENDING);

        // Then
        assertEquals(1, result.size());
        assertEquals(testOrder.getStatus(), result.get(0).getStatus());
        verify(orderRepository, times(1)).findByStatus(Order.OrderStatus.PENDING);
    }

    @Test
    void testGetPendingOrders() {
        // Given
        Order confirmedOrder = new Order();
        confirmedOrder.setStatus(Order.OrderStatus.CONFIRMED);
        
        List<Order> orders = Arrays.asList(testOrder, confirmedOrder);
        when(orderRepository.findAll()).thenReturn(orders);

        // When
        List<Order> result = orderService.getPendingOrders();

        // Then
        assertEquals(1, result.size());
        assertEquals(Order.OrderStatus.PENDING, result.get(0).getStatus());
    }

    @Test
    void testGetHighValueOrders() {
        // Given
        Order lowValueOrder = new Order();
        lowValueOrder.setTotalPrice(new BigDecimal("50.00"));
        
        List<Order> orders = Arrays.asList(testOrder, lowValueOrder);
        when(orderRepository.findAll()).thenReturn(orders);

        // When
        List<Order> result = orderService.getHighValueOrders(100.0);

        // Then
        assertEquals(1, result.size());
        assertTrue(result.get(0).getTotalPrice().doubleValue() > 100.0);
    }

    @Test
    void testGetTotalRevenue() {
        // Given
        when(orderRepository.getTotalRevenue()).thenReturn(299.97);

        // When
        double result = orderService.getTotalRevenue();

        // Then
        assertEquals(299.97, result, 0.01);
        verify(orderRepository, times(1)).getTotalRevenue();
    }

    @Test
    void testGetOrderCount() {
        // Given
        when(orderRepository.count()).thenReturn(5L);

        // When
        long result = orderService.getOrderCount();

        // Then
        assertEquals(5L, result);
        verify(orderRepository, times(1)).count();
    }
}
