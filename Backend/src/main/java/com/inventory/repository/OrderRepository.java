package com.inventory.repository;

import com.inventory.model.Order;
import com.inventory.model.Product;
import com.inventory.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByUser(User user);
    
    List<Order> findByProduct(Product product);
    
    List<Order> findByStatus(Order.OrderStatus status);
    
    List<Order> findByUserAndStatus(User user, Order.OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate")
    List<Order> findOrdersBetweenDates(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId ORDER BY o.orderDate DESC")
    List<Order> findOrdersByUserIdOrderByDateDesc(@Param("userId") Long userId);
    
    @Query("SELECT o FROM Order o WHERE o.product.id = :productId ORDER BY o.orderDate DESC")
    List<Order> findOrdersByProductIdOrderByDateDesc(@Param("productId") Long productId);
    
    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.status = 'CONFIRMED'")
    Double getTotalRevenue();
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status")
    Long countByStatus(@Param("status") Order.OrderStatus status);
    
    @Query("SELECT o FROM Order o ORDER BY o.orderDate DESC")
    List<Order> findAllOrdersOrderByDateDesc();
    
    @Query("SELECT SUM(o.quantity) FROM Order o WHERE o.product.id = :productId AND o.status = 'CONFIRMED'")
    Integer getTotalQuantitySoldForProduct(@Param("productId") Long productId);
}
