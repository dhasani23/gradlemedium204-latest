package com.gradlemedium204.orderprocessing.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.gradlemedium204.awsintegration.model.DynamoDbItem;
import com.gradlemedium204.awsintegration.service.DynamoDbService;
import com.gradlemedium204.orderprocessing.dto.OrderDto;
import com.gradlemedium204.orderprocessing.dto.OrderItemDto;
import com.gradlemedium204.orderprocessing.exception.InventoryException;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Service for managing inventory reservations in DynamoDB.
 * This service handles the reservation of inventory items during order processing
 * and releasing them if the order is cancelled.
 */
@Service
public class InventoryReservationService {
    
    private static final Logger logger = LoggerFactory.getLogger(InventoryReservationService.class);
    
    private final DynamoDbService dynamoDbService;
    private final OrderService orderService;
    
    @Value("${aws.dynamodb.inventory-reservations-table:inventory-reservations}")
    private String inventoryReservationsTable;
    
    /**
     * Constructor with required dependencies.
     * 
     * @param dynamoDbService DynamoDB service for persistence
     * @param orderService Order service for order data access
     */
    @Autowired
    public InventoryReservationService(DynamoDbService dynamoDbService, OrderService orderService) {
        this.dynamoDbService = dynamoDbService;
        this.orderService = orderService;
    }
    
    /**
     * Reserve inventory for an order.
     * 
     * @param orderId Order ID to reserve inventory for
     * @return true if reservation was successful, false otherwise
     */
    public boolean reserveInventory(Long orderId) {
        try {
            OrderDto order = orderService.getOrderById(orderId);
            
            if (order == null || order.getOrderItems() == null || order.getOrderItems().isEmpty()) {
                logger.warn("Cannot reserve inventory for empty or non-existent order: {}", orderId);
                return false;
            }
            
            String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 8);
            
            // Create reservation record
            DynamoDbItem reservationItem = new DynamoDbItem();
            reservationItem.setTableName(inventoryReservationsTable);
            reservationItem.setPartitionKey(reservationId);
            reservationItem.setSortKey(orderId.toString());
            
            // Set attributes
            Map<String, Object> attributes = new HashMap<>();
            attributes.put("orderId", orderId);
            attributes.put("createdAt", System.currentTimeMillis());
            attributes.put("status", "RESERVED");
            
            // Add all items to the reservation
            int itemIndex = 0;
            for (OrderItemDto item : order.getOrderItems()) {
                attributes.put("item_" + itemIndex + "_productId", item.getProductId());
                attributes.put("item_" + itemIndex + "_quantity", item.getQuantity());
                itemIndex++;
            }
            
            reservationItem.setAttributes(attributes);
            
            // Store the reservation in DynamoDB
            dynamoDbService.putItem(reservationItem);
            
            logger.info("Successfully reserved inventory for order ID: {} with reservation ID: {}", 
                    orderId, reservationId);
            
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to reserve inventory for order ID: {}", orderId, e);
            return false;
        }
    }
    
    /**
     * Release previously reserved inventory for an order.
     * 
     * @param orderId Order ID to release inventory for
     */
    public void releaseInventory(Long orderId) {
        try {
            // Find all reservations for this order
            // In a real implementation, we would query for reservations by order ID
            // Here we'll use a simplified approach
            
            // Create a dummy reservation item for the release
            DynamoDbItem releaseItem = new DynamoDbItem();
            releaseItem.setTableName(inventoryReservationsTable);
            releaseItem.setPartitionKey("ORDER-" + orderId);
            
            // Set attributes for release
            Map<String, Object> attributes = new HashMap<>();
            attributes.put("orderId", orderId);
            attributes.put("releasedAt", System.currentTimeMillis());
            attributes.put("status", "RELEASED");
            
            releaseItem.setAttributes(attributes);
            
            // Update the reservation status in DynamoDB
            dynamoDbService.updateItem(releaseItem);
            
            logger.info("Successfully released inventory for order ID: {}", orderId);
            
        } catch (Exception e) {
            logger.error("Failed to release inventory for order ID: {}", orderId, e);
            throw new InventoryException("Failed to release inventory", e);
        }
    }
    
    /**
     * Check if inventory is already reserved for an order.
     * 
     * @param orderId Order ID to check
     * @return true if inventory is reserved, false otherwise
     */
    public boolean isInventoryReserved(Long orderId) {
        try {
            // Simplified implementation - in a real system we would check the actual records
            
            // Create a dummy item for the check
            DynamoDbItem checkItem = dynamoDbService.getItem(
                    inventoryReservationsTable,
                    "ORDER-" + orderId,
                    null);
            
            return checkItem != null && 
                   "RESERVED".equals(checkItem.getAttribute("status"));
            
        } catch (Exception e) {
            logger.error("Error checking if inventory is reserved for order ID: {}", orderId, e);
            return false;
        }
    }
}