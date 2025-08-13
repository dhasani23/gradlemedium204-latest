package com.gradlemedium204.orderprocessing.service;

import com.gradlemedium204.awsintegration.model.DynamoDbItem;
import com.gradlemedium204.awsintegration.service.DynamoDbService;
import com.gradlemedium204.orderprocessing.dto.OrderDto;
import com.gradlemedium204.orderprocessing.entity.Order;
import com.gradlemedium204.orderprocessing.enums.OrderStatus;
import com.gradlemedium204.orderprocessing.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Service class managing order history, customer order retrieval, and order analytics.
 * This service provides methods for retrieving user order history, filtering orders by 
 * date range or status, and generating analytics data about user orders.
 * 
 * The service uses both OrderRepository for database access and DynamoDbService for
 * cached access to frequently accessed order history data.
 */
@Service
public class OrderHistoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderHistoryService.class);
    private static final String ORDER_HISTORY_TABLE = "order_history";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    
    private final OrderRepository orderRepository;
    private final DynamoDbService dynamoDbService;
    private final OrderService orderService;
    
    /**
     * Constructor with required dependencies.
     * 
     * @param orderRepository Repository for accessing order data
     * @param dynamoDbService DynamoDB service for order history caching
     */
    @Autowired
    public OrderHistoryService(OrderRepository orderRepository, DynamoDbService dynamoDbService, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.dynamoDbService = dynamoDbService;
        this.orderService = orderService;
        logger.info("OrderHistoryService initialized");
    }
    
    /**
     * Gets order history for a specific user.
     * This method first attempts to retrieve the history from cache (DynamoDB)
     * and falls back to the database if necessary.
     * 
     * @param userId The ID of the user whose order history to retrieve
     * @return List of OrderDto objects representing the user's order history
     */
    public List<OrderDto> getUserOrderHistory(Long userId) {
        logger.debug("Retrieving order history for user ID: {}", userId);
        
        try {
            // First try to get from cache
            DynamoDbItem cacheItem = dynamoDbService.getItem(
                    ORDER_HISTORY_TABLE, 
                    userId.toString(),
                    null
            );
            
            if (cacheItem != null && cacheItem.containsAttribute("lastUpdated")) {
                logger.debug("Retrieved order history from cache for user ID: {}", userId);
                // In a real implementation, we would deserialize the cached data
                // For now, we'll fall back to the database query
            }
            
            // If cache miss or cache is stale, query database
            return orderService.getOrdersByUserId(userId);
            
        } catch (Exception e) {
            logger.error("Error retrieving order history for user ID: {}", userId, e);
            // Fallback to empty list if all else fails
            return Collections.emptyList();
        }
    }
    
    /**
     * Gets orders by a specific status.
     * 
     * @param status The order status to filter by
     * @return List of OrderDto objects with the specified status
     */
    public List<OrderDto> getOrdersByStatus(OrderStatus status) {
        logger.debug("Retrieving orders with status: {}", status);
        
        if (status == null) {
            throw new IllegalArgumentException("Order status must not be null");
        }
        
        try {
            return orderService.getOrdersByStatus(status);
            
        } catch (Exception e) {
            logger.error("Error retrieving orders by status: {}", status, e);
            throw new RuntimeException("Failed to retrieve orders by status", e);
        }
    }
    
    /**
     * Gets order analytics for a specific user.
     * 
     * @param userId The ID of the user whose order analytics to retrieve
     * @return Map containing various analytics metrics
     */
    public Map<String, Object> getOrderAnalytics(Long userId) {
        logger.debug("Generating order analytics for user ID: {}", userId);
        
        try {
            // Get the user's order history
            List<OrderDto> orderHistory = getUserOrderHistory(userId);
            
            if (orderHistory.isEmpty()) {
                logger.debug("No orders found for user ID: {}", userId);
                return Collections.singletonMap("message", "No order history found for user");
            }
            
            Map<String, Object> analytics = new HashMap<>();
            
            // Total number of orders
            analytics.put("totalOrders", orderHistory.size());
            
            logger.debug("Generated analytics for user ID: {}", userId);
            return analytics;
            
        } catch (Exception e) {
            logger.error("Error generating order analytics for user ID: {}", userId, e);
            throw new RuntimeException("Failed to generate order analytics", e);
        }
    }
    
    /**
     * Clears the cached order history for a specific user.
     * This should be called when a user's orders are updated.
     * 
     * @param userId The user ID whose cache to clear
     */
    public void clearUserOrderHistoryCache(Long userId) {
        try {
            dynamoDbService.deleteItem(ORDER_HISTORY_TABLE, userId.toString(), null);
            logger.debug("Cleared order history cache for user ID: {}", userId);
        } catch (Exception e) {
            logger.warn("Failed to clear order history cache for user ID: {}", userId, e);
        }
    }
}