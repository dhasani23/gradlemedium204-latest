package com.gradlemedium204.orderprocessing.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Utility class containing helper methods for shipping calculations and operations.
 * This class provides functionality for calculating shipping costs, estimating delivery dates,
 * generating tracking numbers, and validating shipping addresses.
 */
public final class ShippingUtils {

    // Shipping rate constants
    private static final BigDecimal BASE_SHIPPING_RATE = new BigDecimal("5.00");
    private static final BigDecimal WEIGHT_MULTIPLIER = new BigDecimal("0.50"); // per pound
    private static final BigDecimal DISTANCE_MULTIPLIER = new BigDecimal("0.05"); // per mile
    
    // Shipping method constants
    private static final String STANDARD_SHIPPING = "STANDARD";
    private static final String EXPRESS_SHIPPING = "EXPRESS";
    private static final String PRIORITY_SHIPPING = "PRIORITY";
    private static final String ECONOMY_SHIPPING = "ECONOMY";
    
    // Delivery time estimates (in days)
    private static final Map<String, Integer> SHIPPING_DAYS = new HashMap<>();
    
    // Regular expressions for address validation
    private static final Pattern ZIP_CODE_PATTERN = Pattern.compile("^\\d{5}(-\\d{4})?$");
    private static final Pattern STREET_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s,.'-]{5,100}$");
    
    // Random number generator for tracking numbers
    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyMMdd");
    
    static {
        // Initialize shipping days map
        SHIPPING_DAYS.put(STANDARD_SHIPPING, 5);
        SHIPPING_DAYS.put(EXPRESS_SHIPPING, 2);
        SHIPPING_DAYS.put(PRIORITY_SHIPPING, 1);
        SHIPPING_DAYS.put(ECONOMY_SHIPPING, 7);
    }
    
    /**
     * Private constructor to prevent instantiation
     */
    private ShippingUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Calculates shipping cost based on weight, distance, and shipping method.
     * The calculation includes:
     * 1. Base shipping cost
     * 2. Additional cost based on weight
     * 3. Additional cost based on distance
     * 4. Multiplier based on shipping method
     *
     * @param weight Weight of the package in pounds
     * @param distance Distance for shipping in miles
     * @param shippingMethod Method of shipping (STANDARD, EXPRESS, PRIORITY, ECONOMY)
     * @return The calculated shipping cost
     * @throws IllegalArgumentException if inputs are invalid or shipping method is unknown
     */
    public static BigDecimal calculateShippingCost(double weight, double distance, String shippingMethod) {
        // Validate inputs
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero");
        }
        
        if (distance <= 0) {
            throw new IllegalArgumentException("Distance must be greater than zero");
        }
        
        if (shippingMethod == null || shippingMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping method cannot be null or empty");
        }
        
        // Normalize shipping method to uppercase for comparison
        String method = shippingMethod.trim().toUpperCase();
        
        // Calculate base cost (base + weight cost + distance cost)
        BigDecimal weightCost = WEIGHT_MULTIPLIER.multiply(BigDecimal.valueOf(weight));
        BigDecimal distanceCost = DISTANCE_MULTIPLIER.multiply(BigDecimal.valueOf(distance));
        BigDecimal baseCost = BASE_SHIPPING_RATE.add(weightCost).add(distanceCost);
        
        // Apply shipping method multiplier
        BigDecimal methodMultiplier;
        switch (method) {
            case STANDARD_SHIPPING:
                methodMultiplier = BigDecimal.ONE; // Standard is the base rate
                break;
            case EXPRESS_SHIPPING:
                methodMultiplier = new BigDecimal("1.5"); // 50% more than standard
                break;
            case PRIORITY_SHIPPING:
                methodMultiplier = new BigDecimal("2.0"); // Twice the standard rate
                break;
            case ECONOMY_SHIPPING:
                methodMultiplier = new BigDecimal("0.8"); // 20% less than standard
                break;
            default:
                throw new IllegalArgumentException("Unknown shipping method: " + shippingMethod);
        }
        
        // Calculate final cost with method multiplier
        BigDecimal finalCost = baseCost.multiply(methodMultiplier);
        
        // Round to 2 decimal places
        return finalCost.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Estimates delivery date based on shipping method and locations.
     * Takes into account the shipping method delivery times and adds
     * an extra day for very distant locations.
     *
     * @param shippingMethod Method of shipping (STANDARD, EXPRESS, PRIORITY, ECONOMY)
     * @param sourceLocation Source location zip code
     * @param destinationLocation Destination location zip code
     * @return Estimated delivery date
     * @throws IllegalArgumentException if inputs are invalid or shipping method is unknown
     */
    public static LocalDate estimateDeliveryDate(String shippingMethod, String sourceLocation, String destinationLocation) {
        // Validate inputs
        if (shippingMethod == null || shippingMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping method cannot be null or empty");
        }
        
        if (sourceLocation == null || destinationLocation == null) {
            throw new IllegalArgumentException("Source and destination locations cannot be null");
        }
        
        // Normalize shipping method
        String method = shippingMethod.trim().toUpperCase();
        
        // Get standard delivery days for the shipping method
        Integer days = SHIPPING_DAYS.get(method);
        if (days == null) {
            throw new IllegalArgumentException("Unknown shipping method: " + shippingMethod);
        }
        
        // Calculate delivery date
        LocalDate today = LocalDate.now();
        LocalDate estimatedDate = today.plusDays(days);
        
        // Add extra day if source and destination are in different regions
        // This is a simplified approach - in a real system, we would use a distance service
        if (!areInSameRegion(sourceLocation, destinationLocation)) {
            estimatedDate = estimatedDate.plusDays(1);
        }
        
        // TODO: Enhance this method to account for weekends and holidays
        
        return estimatedDate;
    }
    
    /**
     * Helper method to check if locations are in the same region
     * This is a simplified implementation that can be expanded
     * to use actual geographic data
     * 
     * @param source Source location zip code
     * @param destination Destination location zip code
     * @return true if both locations are in the same region
     */
    private static boolean areInSameRegion(String source, String destination) {
        // Simple implementation - just check first digit of zip code
        // In a real system, would use more sophisticated location services
        if (source.length() > 0 && destination.length() > 0) {
            return source.charAt(0) == destination.charAt(0);
        }
        return false;
    }

    /**
     * Generates a unique tracking number for shipment.
     * Format: TRACK-[DATE]-[RANDOM]-[CHECKSUM]
     * Example: TRACK-220615-A7B3C2-5
     *
     * @return A unique tracking number string
     */
    public static String generateTrackingNumber() {
        // Get current date in format yyMMdd
        String datePart = LocalDate.now().format(DATE_FORMAT);
        
        // Generate random alphanumeric part (6 characters)
        String randomPart = generateRandomAlphanumeric(6);
        
        // Calculate simple checksum (sum of ASCII values mod 10)
        int checksum = calculateChecksum(datePart + randomPart);
        
        // Combine all parts to form tracking number
        return String.format("TRACK-%s-%s-%d", datePart, randomPart, checksum);
    }
    
    /**
     * Generates a random alphanumeric string of specified length
     * 
     * @param length Length of string to generate
     * @return Random alphanumeric string
     */
    private static String generateRandomAlphanumeric(int length) {
        // Characters to use for random generation
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder sb = new StringBuilder(length);
        
        for (int i = 0; i < length; i++) {
            int index = RANDOM.nextInt(chars.length());
            sb.append(chars.charAt(index));
        }
        
        return sb.toString();
    }
    
    /**
     * Calculates a simple checksum for a string
     * 
     * @param input String to calculate checksum for
     * @return Checksum value (0-9)
     */
    private static int calculateChecksum(String input) {
        int sum = 0;
        for (char c : input.toCharArray()) {
            sum += c;
        }
        return sum % 10;
    }

    /**
     * Validates shipping address format and completeness.
     * Checks if address components are properly formatted and meet
     * minimum requirements for shipping.
     *
     * @param address Full address string to validate
     * @return true if the address is valid, false otherwise
     */
    public static boolean validateShippingAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            return false;
        }
        
        // Check minimum address length
        if (address.length() < 10) {
            return false;
        }
        
        // Check if address has at least two lines (street and city/state/zip)
        String[] lines = address.split("\\r?\\n|,");
        if (lines.length < 2) {
            return false;
        }
        
        // Check for zip code anywhere in address
        boolean hasZipCode = false;
        for (String line : lines) {
            if (ZIP_CODE_PATTERN.matcher(line.trim()).find()) {
                hasZipCode = true;
                break;
            }
        }
        
        if (!hasZipCode) {
            return false;
        }
        
        // Check first line for valid street address format
        String streetLine = lines[0].trim();
        if (!STREET_PATTERN.matcher(streetLine).matches()) {
            return false;
        }
        
        // FIXME: This is a basic validation. Consider using a proper address validation service
        // for production applications to verify address exists and is deliverable.
        
        return true;
    }
}