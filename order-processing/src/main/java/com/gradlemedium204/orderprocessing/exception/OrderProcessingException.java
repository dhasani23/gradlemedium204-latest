package com.gradlemedium204.orderprocessing.exception;

import com.gradlemedium204.common.exception.BaseException;

/**
 * Custom exception for order processing related errors
 * 
 * This exception is thrown when errors occur during the order processing workflow,
 * such as validation failures, business rule violations, or processing errors.
 */
public class OrderProcessingException extends BaseException {
    
    /**
     * Serial version UID for serialization
     */
    private static final long serialVersionUID = 8754329017843991234L;
    
    /**
     * Constructor with message
     * 
     * @param message detailed error message explaining the order processing issue
     */
    public OrderProcessingException(String message) {
        super("ORDER_PROCESSING_ERROR", message);
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message detailed error message explaining the order processing issue
     * @param cause the root cause exception
     */
    public OrderProcessingException(String message, Throwable cause) {
        super("ORDER_PROCESSING_ERROR", message, cause);
    }
    
    /**
     * Creates an exception for order validation failures
     * 
     * @param message validation error message
     * @return a new OrderProcessingException with appropriate error code
     */
    public static OrderProcessingException validationError(String message) {
        return new OrderProcessingException("ORDER_VALIDATION_ERROR", message);
    }
    
    /**
     * Creates an exception for order state transition errors
     * 
     * @param currentState the current order state
     * @param targetState the invalid target state
     * @return a new OrderProcessingException with appropriate error code and context
     */
    public static OrderProcessingException invalidStateTransition(String currentState, String targetState) {
        OrderProcessingException ex = new OrderProcessingException(
            "ORDER_STATE_ERROR", 
            String.format("Invalid order state transition from %s to %s", currentState, targetState)
        );
        ex.addContext("currentState", currentState);
        ex.addContext("targetState", targetState);
        return ex;
    }
    
    /**
     * Constructor with custom error code and message
     * 
     * @param errorCode specific error code for the issue
     * @param message detailed error message
     */
    private OrderProcessingException(String errorCode, String message) {
        super(errorCode, message);
    }
}