package com.gradlemedium204.orderprocessing.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.UUID;

/**
 * Utility class providing helper methods for order operations.
 * This class contains static methods for common order-related operations like
 * generating order numbers, validation, and formatting.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public class OrderUtils {
    
    private static final String ORDER_PREFIX = "ORD-";
    private static final String PAYMENT_PREFIX = "PAY-";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyMMdd");
    private static final Random RANDOM = new Random();
    
    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private OrderUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
    
    /**
     * Generates a unique order number in the format "ORD-YYMMDD-XXXX" where
     * YYMMDD is the current date and XXXX is a random alphanumeric sequence.
     * 
     * @return A unique order number string
     */
    public static String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DATE_FORMAT);
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        
        return ORDER_PREFIX + datePart + "-" + randomPart;
    }
    
    /**
     * Generates a unique payment reference in the format "PAY-YYMMDD-XXXX" where
     * YYMMDD is the current date and XXXX is a random alphanumeric sequence.
     * 
     * @return A unique payment reference string
     */
    public static String generatePaymentReference() {
        String datePart = LocalDateTime.now().format(DATE_FORMAT);
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        
        return PAYMENT_PREFIX + datePart + "-" + randomPart;
    }
    
    /**
     * Formats a shipping address into a standardized format.
     * 
     * @param addressLine1 First line of address
     * @param addressLine2 Second line of address (optional)
     * @param city City name
     * @param state State or province code
     * @param zipCode Postal code
     * @param country Country name
     * @return Formatted address string
     */
    public static String formatShippingAddress(String addressLine1, String addressLine2,
                                              String city, String state, String zipCode, String country) {
        StringBuilder addressBuilder = new StringBuilder();
        addressBuilder.append(addressLine1);
        
        if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
            addressBuilder.append(", ").append(addressLine2);
        }
        
        addressBuilder.append(", ").append(city)
                      .append(", ").append(state)
                      .append(" ").append(zipCode)
                      .append(", ").append(country);
        
        return addressBuilder.toString();
    }
    
    /**
     * Validates an order number format.
     * 
     * @param orderNumber The order number to validate
     * @return true if the order number is in the correct format, false otherwise
     */
    public static boolean isValidOrderNumber(String orderNumber) {
        if (orderNumber == null || orderNumber.isEmpty()) {
            return false;
        }
        
        // Check if the order number follows the expected format
        return orderNumber.startsWith(ORDER_PREFIX) && 
               orderNumber.length() >= ORDER_PREFIX.length() + 8;
    }
    
    /**
     * Validates a payment reference format.
     * 
     * @param paymentReference The payment reference to validate
     * @return true if the payment reference is in the correct format, false otherwise
     */
    public static boolean isValidPaymentReference(String paymentReference) {
        if (paymentReference == null || paymentReference.isEmpty()) {
            return false;
        }
        
        // Check if the payment reference follows the expected format
        return paymentReference.startsWith(PAYMENT_PREFIX) && 
               paymentReference.length() >= PAYMENT_PREFIX.length() + 8;
    }
    
    /**
     * Extracts the date part from an order number.
     * 
     * @param orderNumber The order number to extract date from
     * @return The date part of the order number or null if invalid format
     */
    public static String extractDateFromOrderNumber(String orderNumber) {
        if (!isValidOrderNumber(orderNumber)) {
            return null;
        }
        
        String[] parts = orderNumber.split("-");
        if (parts.length < 2) {
            return null;
        }
        
        return parts[1];
    }
}