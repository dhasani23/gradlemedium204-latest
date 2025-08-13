package com.gradlemedium204.orderprocessing.enums;

/**
 * Enumeration defining payment status for order payments.
 * 
 * This enum represents the various states a payment can be in throughout the order
 * payment lifecycle, from the initial pending state through processing to either
 * completion or failure, and finally possible refund state.
 * 
 * The payment status is typically used by the PaymentService to track and update
 * the current state of payments associated with orders.
 */
public enum PaymentStatus {
    /**
     * Payment is pending and has not been processed yet.
     * This is typically the initial status for a new payment.
     */
    PENDING,
    
    /**
     * Payment is currently being processed by the payment gateway.
     * This is a transitional state between pending and either completed or failed.
     */
    PROCESSING,
    
    /**
     * Payment has been successfully completed and funds have been transferred.
     * This indicates a successful payment transaction.
     */
    COMPLETED,
    
    /**
     * Payment has failed due to an error or rejection by the payment processor.
     * This may be due to insufficient funds, card validation failures, or other errors.
     */
    FAILED,
    
    /**
     * Payment has been refunded back to the customer.
     * This status is used when a previously completed payment is reversed.
     * 
     * TODO: Consider adding partial refund support with amount tracking
     */
    REFUNDED;
    
    /**
     * Determines if this payment status represents a terminal state in the payment lifecycle.
     * Terminal states include COMPLETED, FAILED, and REFUNDED.
     * 
     * @return true if this is a terminal payment status, false otherwise
     */
    public boolean isTerminalState() {
        return this == COMPLETED || this == FAILED || this == REFUNDED;
    }
    
    /**
     * Determines if this payment status represents a successful payment.
     * Only COMPLETED is considered a successful state.
     * 
     * @return true if this is a successful payment status, false otherwise
     */
    public boolean isSuccessful() {
        return this == COMPLETED;
    }
}