package com.gradlemedium204.orderprocessing.enums;

/**
 * Enumeration defining various shipment statuses throughout the shipment lifecycle.
 * This enum represents all possible states of a shipment from creation to delivery or return.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public enum ShipmentStatus {
    /**
     * Shipment has been created but not yet processed.
     */
    CREATED,
    
    /**
     * Shipment has been processed and is ready for pickup by carrier.
     */
    PROCESSED,
    
    /**
     * Shipment has been picked up by the carrier.
     */
    PICKED_UP,
    
    /**
     * Shipment is in transit to the destination.
     */
    IN_TRANSIT,
    
    /**
     * Shipment is out for delivery.
     */
    OUT_FOR_DELIVERY,
    
    /**
     * Shipment has been delivered to the recipient.
     */
    DELIVERED,
    
    /**
     * Delivery attempt was made but failed.
     */
    DELIVERY_FAILED,
    
    /**
     * Shipment is being returned to sender.
     */
    RETURNING,
    
    /**
     * Shipment has been returned to sender.
     */
    RETURNED;
    
    /**
     * Checks if the shipment status represents a terminal state.
     * 
     * @return true if the status is a terminal state (DELIVERED or RETURNED), false otherwise
     */
    public boolean isTerminalState() {
        return this == DELIVERED || this == RETURNED;
    }
    
    /**
     * Checks if delivery has been attempted.
     * 
     * @return true if delivery has been attempted, false otherwise
     */
    public boolean isDeliveryAttempted() {
        return this == DELIVERED || this == DELIVERY_FAILED;
    }
}