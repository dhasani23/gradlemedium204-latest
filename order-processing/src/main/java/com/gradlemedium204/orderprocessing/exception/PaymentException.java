package com.gradlemedium204.orderprocessing.exception;

import com.gradlemedium204.common.exception.BaseException;

/**
 * Custom exception for payment processing related errors.
 * 
 * This exception is thrown when payment processing operations encounter errors
 * such as payment failures, validation issues, or gateway connectivity problems.
 * 
 * @author GradleMedium204 Team
 * @version 1.0
 */
public class PaymentException extends BaseException {

    /**
     * Serial version UID for serialization.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new PaymentException with the specified error message.
     * 
     * @param message the detailed error message
     */
    public PaymentException(String message) {
        super("PAYMENT_ERROR", message);
    }

    /**
     * Constructs a new PaymentException with the specified error message and cause.
     * 
     * @param message the detailed error message
     * @param cause the cause of the exception
     */
    public PaymentException(String message, Throwable cause) {
        super("PAYMENT_ERROR", message, cause);
    }
    
    /**
     * Constructs a new PaymentException with a specific error code, message and cause.
     * 
     * @param errorCode the specific error code for this payment exception
     * @param message the detailed error message
     * @param cause the cause of the exception
     */
    public PaymentException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
    
    /**
     * Constructs a new PaymentException with a specific error code and message.
     * 
     * @param errorCode the specific error code for this payment exception
     * @param message the detailed error message
     */
    public PaymentException(String errorCode, String message) {
        super(errorCode, message);
    }
    
    // FIXME: Add payment-specific context methods if required by the application
}