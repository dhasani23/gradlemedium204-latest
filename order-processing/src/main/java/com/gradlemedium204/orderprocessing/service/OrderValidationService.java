package com.gradlemedium204.orderprocessing.service;

import com.gradlemedium204.orderprocessing.entity.Order;
import com.gradlemedium204.orderprocessing.entity.OrderItem;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Service class for validating order data, business rules, and constraints.
 * This service verifies that orders meet all business requirements before
 * they can be processed.
 *
 * @author gradlemedium204
 * @version 1.0
 */
@Service
public class OrderValidationService {
    private static final Logger logger = LoggerFactory.getLogger(OrderValidationService.class);
    
    // Constants for validation rules
    private static final BigDecimal MINIMUM_ORDER_AMOUNT = new BigDecimal("10.00");
    private static final BigDecimal MAXIMUM_ORDER_AMOUNT = new BigDecimal("50000.00");
    private static final int MAXIMUM_ITEMS_PER_ORDER = 100;
    private static final int MAXIMUM_ADDRESS_LENGTH = 500;
    
    // Regular expression for valid shipping address format
    private static final Pattern ADDRESS_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9\\s,.'-]{5,}$");
    
    // Service dependency for inventory validation
    private final InventoryService inventoryService;
    
    /**
     * Constructor with required dependencies
     * 
     * @param inventoryService Service for validating inventory availability
     */
    @Autowired
    public OrderValidationService(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    
    /**
     * Validates complete order data and business rules.
     * This method performs a comprehensive validation of the entire order,
     * including items, address, amounts, and business constraints.
     * 
     * @param order The order to validate
     * @return true if the order passes all validation checks, false otherwise
     */
    public boolean validateOrder(Order order) {
        logger.debug("Validating order: {}", order);
        
        if (order == null) {
            logger.warn("Order validation failed: Order is null");
            return false;
        }
        
        // Check basic order data
        if (order.getOrderNumber() == null || order.getOrderNumber().trim().isEmpty()) {
            logger.warn("Order validation failed: Missing order number");
            return false;
        }
        
        if (order.getUser() == null) {
            logger.warn("Order validation failed: Missing user information");
            return false;
        }
        
        // Validate items in order
        List<OrderItem> orderItems = order.getOrderItems();
        if (orderItems == null || orderItems.isEmpty()) {
            logger.warn("Order validation failed: No items in order");
            return false;
        }
        
        // Validate that order doesn't exceed maximum item count
        if (orderItems.size() > MAXIMUM_ITEMS_PER_ORDER) {
            logger.warn("Order validation failed: Too many items in order ({})", orderItems.size());
            return false;
        }
        
        // Validate all items in the order
        if (!validateOrderItems(orderItems)) {
            logger.warn("Order validation failed: One or more invalid items");
            return false;
        }
        
        // Validate shipping address
        if (!validateShippingAddress(order.getShippingAddress())) {
            logger.warn("Order validation failed: Invalid shipping address");
            return false;
        }
        
        // Validate billing address if different from shipping
        if (!order.getShippingAddress().equals(order.getBillingAddress())) {
            if (!validateShippingAddress(order.getBillingAddress())) {
                logger.warn("Order validation failed: Invalid billing address");
                return false;
            }
        }
        
        // Calculate and validate order total
        BigDecimal calculatedTotal = order.calculateTotal();
        if (!validateOrderAmount(calculatedTotal)) {
            logger.warn("Order validation failed: Invalid order amount: {}", calculatedTotal);
            return false;
        }
        
        // Check if total matches the calculated sum of items
        if (calculatedTotal.compareTo(order.getTotalAmount()) != 0) {
            logger.warn("Order validation failed: Total amount mismatch. Expected: {}, Actual: {}", 
                    calculatedTotal, order.getTotalAmount());
            return false;
        }
        
        logger.info("Order validation succeeded for order: {}", order.getOrderNumber());
        return true;
    }
    
    /**
     * Validates order items for availability and pricing.
     * Checks each item in the list to ensure it's valid and in stock.
     * 
     * @param orderItems List of order items to validate
     * @return true if all items are valid, false otherwise
     */
    public boolean validateOrderItems(List<OrderItem> orderItems) {
        if (orderItems == null || orderItems.isEmpty()) {
            logger.warn("Order items validation failed: Empty item list");
            return false;
        }
        
        for (OrderItem item : orderItems) {
            // Check if item is valid
            if (item == null || !item.isValid()) {
                logger.warn("Order item validation failed: Invalid item data");
                return false;
            }
            
            // Check if product exists
            if (item.getProduct() == null) {
                logger.warn("Order item validation failed: Missing product reference");
                return false;
            }
            
            // Check product availability in inventory
            if (!inventoryService.checkInventoryAvailability(item.getProduct().getId(), item.getQuantity())) {
                logger.warn("Order item validation failed: Insufficient inventory for product {} (requested: {})", 
                        item.getProduct().getId(), item.getQuantity());
                return false;
            }
            
            // Verify item pricing
            if (item.getUnitPrice() == null || item.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
                logger.warn("Order item validation failed: Invalid unit price for product {}", 
                        item.getProduct().getId());
                return false;
            }
            
            // Verify total price calculation for item
            BigDecimal expectedTotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            if (expectedTotal.compareTo(item.getTotalPrice()) != 0) {
                logger.warn("Order item validation failed: Price calculation mismatch for product {}. Expected: {}, Actual: {}", 
                        item.getProduct().getId(), expectedTotal, item.getTotalPrice());
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Validates shipping address format and deliverability.
     * Ensures the address is properly formatted and meets minimum requirements.
     * 
     * @param address Shipping address to validate
     * @return true if the address is valid, false otherwise
     */
    public boolean validateShippingAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            logger.warn("Address validation failed: Empty address");
            return false;
        }
        
        // Check address length
        if (address.length() > MAXIMUM_ADDRESS_LENGTH) {
            logger.warn("Address validation failed: Address too long ({} chars)", address.length());
            return false;
        }
        
        // Validate address format using regex pattern
        if (!ADDRESS_PATTERN.matcher(address).matches()) {
            logger.warn("Address validation failed: Invalid address format");
            return false;
        }
        
        // TODO: Implement more sophisticated address validation
        // This might include postal code validation, city verification, etc.
        
        // FIXME: Add integration with address verification service
        // This should verify if address is deliverable
        
        return true;
    }
    
    /**
     * Validates order amount is within acceptable limits.
     * Checks if the order total is within minimum and maximum allowable limits.
     * 
     * @param amount The order amount to validate
     * @return true if the amount is valid, false otherwise
     */
    public boolean validateOrderAmount(BigDecimal amount) {
        if (amount == null) {
            logger.warn("Amount validation failed: Amount is null");
            return false;
        }
        
        // Check minimum order amount
        if (amount.compareTo(MINIMUM_ORDER_AMOUNT) < 0) {
            logger.warn("Amount validation failed: Amount below minimum ({})", MINIMUM_ORDER_AMOUNT);
            return false;
        }
        
        // Check maximum order amount
        if (amount.compareTo(MAXIMUM_ORDER_AMOUNT) > 0) {
            logger.warn("Amount validation failed: Amount exceeds maximum ({})", MAXIMUM_ORDER_AMOUNT);
            return false;
        }
        
        // Check for negative amount (should never happen but best to validate)
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            logger.warn("Amount validation failed: Negative amount ({})", amount);
            return false;
        }
        
        // TODO: Implement additional business rules for order amounts
        // This might include fraud detection for unusual order amounts
        
        return true;
    }
}