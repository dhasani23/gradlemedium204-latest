package com.gradlemedium204.orderprocessing.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Service class calculating shipping costs based on weight, distance, and shipping method.
 * This service provides functionality to calculate shipping costs, estimate delivery times,
 * and retrieve available shipping methods for order processing.
 */
public class ShippingCalculatorService {

    /**
     * Base shipping rate per unit weight
     */
    private BigDecimal baseShippingRate;
    
    /**
     * Distance multiplier for shipping cost calculation
     */
    private BigDecimal distanceMultiplier;
    
    // Shipping method constants
    private static final String STANDARD_SHIPPING = "STANDARD";
    private static final String EXPRESS_SHIPPING = "EXPRESS";
    private static final String PRIORITY_SHIPPING = "PRIORITY";
    private static final String ECONOMY_SHIPPING = "ECONOMY";
    
    // Shipping method multipliers
    private final Map<String, BigDecimal> methodMultipliers;
    
    // Delivery time estimates (in days) by shipping method
    private final Map<String, Integer> deliveryTimeEstimates;
    
    // Address validation pattern
    private static final Pattern ZIP_CODE_PATTERN = Pattern.compile("^\\d{5}(-\\d{4})?$");

    /**
     * Constructor with default shipping rates
     */
    public ShippingCalculatorService() {
        this.baseShippingRate = new BigDecimal("5.00");
        this.distanceMultiplier = new BigDecimal("0.05");
        
        this.methodMultipliers = new HashMap<>();
        methodMultipliers.put(STANDARD_SHIPPING, BigDecimal.ONE);
        methodMultipliers.put(EXPRESS_SHIPPING, new BigDecimal("1.5"));
        methodMultipliers.put(PRIORITY_SHIPPING, new BigDecimal("2.0"));
        methodMultipliers.put(ECONOMY_SHIPPING, new BigDecimal("0.8"));
        
        this.deliveryTimeEstimates = new HashMap<>();
        deliveryTimeEstimates.put(STANDARD_SHIPPING, 5);
        deliveryTimeEstimates.put(EXPRESS_SHIPPING, 2);
        deliveryTimeEstimates.put(PRIORITY_SHIPPING, 1);
        deliveryTimeEstimates.put(ECONOMY_SHIPPING, 7);
    }

    /**
     * Constructor with custom shipping rates
     * 
     * @param baseShippingRate Base rate per unit weight
     * @param distanceMultiplier Multiplier for distance calculations
     */
    public ShippingCalculatorService(BigDecimal baseShippingRate, BigDecimal distanceMultiplier) {
        this();
        this.baseShippingRate = baseShippingRate;
        this.distanceMultiplier = distanceMultiplier;
    }

    /**
     * Calculates shipping cost based on weight, distance, and shipping method.
     * The formula accounts for:
     * - Base cost from package weight
     * - Additional cost based on distance
     * - Multiplier based on shipping method speed
     *
     * @param weight Weight of the package in pounds
     * @param distance Distance for shipping in miles
     * @param shippingMethod Method of shipping (STANDARD, EXPRESS, PRIORITY, ECONOMY)
     * @return The calculated shipping cost
     * @throws IllegalArgumentException if inputs are invalid or shipping method is unknown
     */
    public BigDecimal calculateShippingCost(double weight, double distance, String shippingMethod) {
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
        
        // Calculate weight-based cost
        BigDecimal weightCost = baseShippingRate.multiply(BigDecimal.valueOf(weight));
        
        // Calculate distance-based cost
        BigDecimal distanceCost = distanceMultiplier.multiply(BigDecimal.valueOf(distance));
        
        // Calculate base cost (weight cost + distance cost)
        BigDecimal baseCost = weightCost.add(distanceCost);
        
        // Get shipping method multiplier
        BigDecimal methodMultiplier = methodMultipliers.get(method);
        if (methodMultiplier == null) {
            throw new IllegalArgumentException("Unknown shipping method: " + shippingMethod);
        }
        
        // Calculate final cost with method multiplier
        BigDecimal finalCost = baseCost.multiply(methodMultiplier);
        
        // Round to 2 decimal places
        return finalCost.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Returns a list of available shipping methods
     *
     * @return List of shipping method codes
     */
    public List<String> getShippingMethods() {
        return Arrays.asList(
            STANDARD_SHIPPING,
            EXPRESS_SHIPPING,
            PRIORITY_SHIPPING,
            ECONOMY_SHIPPING
        );
    }

    /**
     * Calculates distance between two addresses.
     * This method uses a simple implementation based on zip codes.
     * In a production environment, this would integrate with a mapping service API.
     *
     * @param sourceAddress Source address string
     * @param destinationAddress Destination address string
     * @return Estimated distance in miles
     * @throws IllegalArgumentException if addresses are invalid
     */
    public double calculateDistance(String sourceAddress, String destinationAddress) {
        if (sourceAddress == null || destinationAddress == null) {
            throw new IllegalArgumentException("Source and destination addresses cannot be null");
        }
        
        // Extract zip codes from addresses
        String sourceZip = extractZipCode(sourceAddress);
        String destZip = extractZipCode(destinationAddress);
        
        if (sourceZip == null || destZip == null) {
            throw new IllegalArgumentException("Could not extract valid zip codes from addresses");
        }
        
        // Simple distance calculation based on zip code first digits
        // In a real system, this would use actual geocoding and distance calculation
        int regionDiff = Math.abs(sourceZip.charAt(0) - destZip.charAt(0));
        
        // Base distance calculation - this is simplified
        // In production, would use actual geographic coordinates and distance formulas
        double baseDistance = 50.0 + (regionDiff * 500.0);
        
        // Add some variability based on remaining digits
        double variability = (sourceZip.hashCode() + destZip.hashCode()) % 200;
        
        // TODO: Replace this simplified implementation with actual distance calculation
        // using a mapping service API like Google Maps Distance Matrix API
        
        return baseDistance + variability;
    }

    /**
     * Helper method to extract zip code from an address string
     * 
     * @param address Full address string
     * @return Zip code if found, null otherwise
     */
    private String extractZipCode(String address) {
        // Simple regex to find US zip code pattern in address
        java.util.regex.Matcher matcher = ZIP_CODE_PATTERN.matcher(address);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    /**
     * Estimates delivery time in days based on shipping distance and method.
     * The estimate includes:
     * - Base time for the shipping method
     * - Additional days based on distance
     *
     * @param distance Distance in miles
     * @param shippingMethod Method of shipping
     * @return Estimated delivery time in days
     * @throws IllegalArgumentException if inputs are invalid or shipping method is unknown
     */
    public int estimateDeliveryTime(double distance, String shippingMethod) {
        // Validate inputs
        if (distance <= 0) {
            throw new IllegalArgumentException("Distance must be greater than zero");
        }
        
        if (shippingMethod == null || shippingMethod.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping method cannot be null or empty");
        }
        
        // Normalize shipping method
        String method = shippingMethod.trim().toUpperCase();
        
        // Get base delivery time for the shipping method
        Integer baseTime = deliveryTimeEstimates.get(method);
        if (baseTime == null) {
            throw new IllegalArgumentException("Unknown shipping method: " + shippingMethod);
        }
        
        // Calculate additional days based on distance
        int additionalDays = 0;
        if (distance > 1000) {
            additionalDays = 2;
        } else if (distance > 500) {
            additionalDays = 1;
        }
        
        // FIXME: Current implementation doesn't account for weekends and holidays
        // Should integrate with a calendar service to provide more accurate estimates
        
        return baseTime + additionalDays;
    }

    /**
     * Sets the base shipping rate
     * 
     * @param baseShippingRate New base shipping rate
     */
    public void setBaseShippingRate(BigDecimal baseShippingRate) {
        if (baseShippingRate == null || baseShippingRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base shipping rate must be greater than zero");
        }
        this.baseShippingRate = baseShippingRate;
    }

    /**
     * Sets the distance multiplier
     * 
     * @param distanceMultiplier New distance multiplier
     */
    public void setDistanceMultiplier(BigDecimal distanceMultiplier) {
        if (distanceMultiplier == null || distanceMultiplier.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Distance multiplier must be non-negative");
        }
        this.distanceMultiplier = distanceMultiplier;
    }
}