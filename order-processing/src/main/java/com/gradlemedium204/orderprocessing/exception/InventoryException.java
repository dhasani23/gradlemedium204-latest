package com.gradlemedium204.orderprocessing.exception;

import com.gradlemedium204.common.exception.BaseException;

/**
 * Custom exception for inventory related errors during order processing.
 * This exception is thrown when operations related to inventory management
 * encounter errors such as insufficient stock, inventory reservation failures,
 * or inventory validation issues.
 * 
 * @author gradlemedium204
 */
public class InventoryException extends BaseException {

    /** Serial version UID for serialization. */
    private static final long serialVersionUID = 1L;

    /**
     * Constructs a new inventory exception with the specified error message.
     * 
     * @param message the detail message explaining the inventory error
     */
    public InventoryException(String message) {
        super(message);
    }

    /**
     * Constructs a new inventory exception with the specified error message and cause.
     * 
     * @param message the detail message explaining the inventory error
     * @param cause the cause of this exception (which is saved for later retrieval by the {@link #getCause()} method)
     */
    public InventoryException(String message, Throwable cause) {
        super(message);
        initCause(cause);
    }

    // TODO: Add inventory-specific error codes for different types of inventory errors
    
    // FIXME: Add proper logging for inventory exceptions with appropriate context information
}