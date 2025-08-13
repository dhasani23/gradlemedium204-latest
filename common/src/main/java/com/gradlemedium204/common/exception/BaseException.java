package com.gradlemedium204.common.exception;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * Base exception class for all application-specific exceptions
 * Extends RuntimeException to avoid requiring explicit exception handling
 * Provides support for error codes and contextual information
 */
@Getter
public class BaseException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Unique error code identifying the type of exception
     */
    private final String errorCode;
    
    /**
     * Additional context information about the exception
     */
    private final Map<String, Object> context;
    
    /**
     * Constructor with error message
     * 
     * @param message detailed error message
     */
    public BaseException(String message) {
        this("BASE_ERROR", message);
    }
    
    /**
     * Constructor with error code and message
     * 
     * @param errorCode unique error code
     * @param message detailed error message
     */
    public BaseException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.context = new HashMap<>();
    }
    
    /**
     * Constructor with error code, message, and cause
     * 
     * @param errorCode unique error code
     * @param message detailed error message
     * @param cause the cause of this exception
     */
    public BaseException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = new HashMap<>();
    }
    
    /**
     * Adds context information to the exception
     * 
     * @param key context key
     * @param value context value
     * @return this exception instance for method chaining
     */
    public BaseException addContext(String key, Object value) {
        context.put(key, value);
        return this;
    }
}