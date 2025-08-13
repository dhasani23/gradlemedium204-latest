package com.gradlemedium204.common.exception;

import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Base business exception class for domain-specific exceptions.
 * This exception provides support for error codes and additional context information
 * that can be used for detailed error reporting and handling.
 */
@Getter
public class BusinessException extends RuntimeException {
    
    /**
     * Unique error code identifying the type of business exception.
     */
    private final String errorCode;
    
    /**
     * Additional context information about the exception.
     * This map can contain any relevant key-value pairs that provide more details about the error.
     */
    private final Map<String, Object> context;
    
    /**
     * Constructs a new BusinessException with the specified error code and message.
     *
     * @param errorCode unique error code identifying the type of business exception
     * @param message detailed error message
     */
    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.context = new HashMap<>();
    }
    
    /**
     * Constructs a new BusinessException with the specified error code, message, and cause.
     *
     * @param errorCode unique error code identifying the type of business exception
     * @param message detailed error message
     * @param cause the throwable that caused this exception
     */
    public BusinessException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = new HashMap<>();
    }
    
    /**
     * Adds context information to the exception.
     * This method allows attaching additional metadata to the exception that can help
     * with debugging or providing more details about the error condition.
     *
     * @param key the context key
     * @param value the context value
     * @return this BusinessException instance for method chaining
     */
    public BusinessException addContext(String key, Object value) {
        if (key != null) {
            // FIXME: Consider validating value object to prevent serialization issues
            this.context.put(key, value);
        }
        return this;
    }
    
    /**
     * Returns an unmodifiable view of the context map.
     * This prevents external code from modifying the exception context directly.
     *
     * @return unmodifiable map of context information
     */
    public Map<String, Object> getContext() {
        return Collections.unmodifiableMap(context);
    }
    
    @Override
    public String toString() {
        return String.format("BusinessException[errorCode=%s, message=%s, context=%s]", 
                errorCode, getMessage(), context);
    }
    
    // TODO: Add support for internationalized error messages
    // TODO: Consider adding severity levels to exceptions
}