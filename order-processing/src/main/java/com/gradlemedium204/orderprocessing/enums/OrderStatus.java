package com.gradlemedium204.orderprocessing.enums;

/**
 * Enumeration defining various order statuses throughout the order lifecycle.
 * This enum represents all possible states of an order from creation to completion or cancellation.
 * It's used across the order processing module for tracking and updating order status.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public enum OrderStatus {
    /**
     * Order is pending processing - initial state for new orders
     * Orders in this state haven't been validated or processed yet
     */
    PENDING,
    
    /**
     * Order has been confirmed by the system
     * Indicates the order has passed validation and is ready for processing
     */
    CONFIRMED,
    
    /**
     * Order is being processed
     * This status indicates the order is in the fulfillment pipeline
     */
    PROCESSING,
    
    /**
     * Order has been shipped
     * The order has left the warehouse and is en route to the customer
     */
    SHIPPED,
    
    /**
     * Order has been delivered
     * Final successful state indicating the customer has received their order
     */
    DELIVERED,
    
    /**
     * Order has been cancelled
     * Terminal state for orders that have been cancelled by customer or system
     * 
     * TODO: Consider adding reason codes for different cancellation scenarios
     */
    CANCELLED,
    
    /**
     * Order has failed processing
     * Terminal state for orders that couldn't be processed due to system errors
     */
    FAILED;
    
    /**
     * Checks if the order status represents a terminal state.
     * Terminal states are those where no further status changes are expected.
     * 
     * @return true if the status is a terminal state (DELIVERED, CANCELLED, or FAILED), false otherwise
     */
    public boolean isTerminalState() {
        return this == DELIVERED || this == CANCELLED || this == FAILED;
    }
    
    /**
     * Checks if the order status allows for cancellation.
     * Orders can typically be cancelled before shipping.
     * 
     * @return true if the order can be cancelled, false otherwise
     */
    public boolean canBeCancelled() {
        // Orders can be cancelled if they haven't been shipped yet
        return this == PENDING || this == CONFIRMED || this == PROCESSING;
    }
    
    /**
     * Determines if the current status can transition to the target status
     * based on valid order workflow rules.
     * 
     * @param targetStatus the status to transition to
     * @return true if transition is allowed, false otherwise
     */
    public boolean canTransitionTo(OrderStatus targetStatus) {
        if (this.isTerminalState()) {
            return false; // Terminal states cannot transition
        }
        
        switch (this) {
            case PENDING:
                return targetStatus == CONFIRMED || targetStatus == CANCELLED;
                
            case CONFIRMED:
                return targetStatus == PROCESSING || targetStatus == CANCELLED;
                
            case PROCESSING:
                return targetStatus == SHIPPED || targetStatus == CANCELLED;
                
            case SHIPPED:
                return targetStatus == DELIVERED;
                
            default:
                return false;
        }
    }
}