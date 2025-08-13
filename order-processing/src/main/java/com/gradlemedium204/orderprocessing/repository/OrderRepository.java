package com.gradlemedium204.orderprocessing.repository;

import com.gradlemedium204.orderprocessing.entity.Order;
import com.gradlemedium204.orderprocessing.enums.OrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Order entity operations.
 * This interface provides methods for CRUD operations and custom queries on Order entities.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find orders by user ID.
     * 
     * @param userId The ID of the user
     * @return List of orders for the specified user
     */
    List<Order> findByUser_Id(Long userId);
    
    /**
     * Find orders by status.
     * 
     * @param status The order status to filter by
     * @return List of orders with the specified status
     */
    List<Order> findByStatus(OrderStatus status);
    
    /**
     * Find orders created after a specific date.
     * 
     * @param date The cutoff date
     * @return List of orders created after the specified date
     */
    List<Order> findByOrderDateAfter(LocalDateTime date);
    
    /**
     * Find orders by user ID and status.
     * 
     * @param userId The ID of the user
     * @param status The order status to filter by
     * @return List of orders for the specified user with the specified status
     */
    List<Order> findByUser_IdAndStatus(Long userId, OrderStatus status);
    
    /**
     * Find orders by order number.
     * 
     * @param orderNumber The order number to search for
     * @return The order with the specified order number
     */
    Order findByOrderNumber(String orderNumber);
    
    /**
     * Count orders by status.
     * 
     * @param status The order status to count
     * @return The number of orders with the specified status
     */
    Long countByStatus(OrderStatus status);
    
    /**
     * Find the latest orders by user ID.
     * 
     * @param userId The ID of the user
     * @param limit The maximum number of orders to return
     * @return List of the latest orders for the specified user
     */
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId ORDER BY o.orderDate DESC")
    List<Order> findLatestOrdersByUserId(@Param("userId") Long userId, @Param("limit") int limit);
    
    /**
     * Find orders with total amount greater than the specified value.
     * 
     * @param amount The amount threshold
     * @return List of orders with total amount greater than the specified value
     */
    List<Order> findByTotalAmountGreaterThan(java.math.BigDecimal amount);
}