package com.gradlemedium204.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper class to provide consistent response structure across all REST endpoints.
 * This class encapsulates common response fields and provides static factory methods for creating 
 * successful and error responses.
 * 
 * @param <T> The type of data payload in the response
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    /**
     * Indicates if the API call was successful
     */
    private boolean success;
    
    /**
     * Human-readable message describing the result
     */
    private String message;
    
    /**
     * Generic data payload of the response
     */
    private T data;
    
    /**
     * Timestamp when the response was generated
     */
    private LocalDateTime timestamp;
    
    /**
     * Error code if the operation failed
     */
    private String errorCode;
    
    /**
     * Default constructor initializing the timestamp to current time
     */
    public ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Parameterized constructor
     * 
     * @param success Indicates if the operation was successful
     * @param message Human-readable message
     * @param data Response payload
     * @param errorCode Error code in case of failure
     */
    public ApiResponse(boolean success, String message, T data, String errorCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errorCode = errorCode;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Creates a successful response with provided data
     * 
     * @param data Response payload
     * @param <T> Type of the payload
     * @return A successful ApiResponse containing the provided data
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Operation successful", data, null);
    }
    
    /**
     * Creates a successful response with provided data and custom message
     * 
     * @param data Response payload
     * @param message Custom success message
     * @param <T> Type of the payload
     * @return A successful ApiResponse containing the provided data and message
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, null);
    }
    
    /**
     * Creates an error response with provided message and error code
     * 
     * @param message Error message describing what went wrong
     * @param errorCode Specific error code for the failure
     * @param <T> Type parameter for generic compatibility
     * @return An error ApiResponse with the provided details
     */
    public static <T> ApiResponse<T> error(String message, String errorCode) {
        return new ApiResponse<>(false, message, null, errorCode);
    }
    
    /**
     * Creates an error response with provided message, error code, and optional payload
     * 
     * @param message Error message describing what went wrong
     * @param errorCode Specific error code for the failure
     * @param data Optional data to include with the error response
     * @param <T> Type parameter for the payload
     * @return An error ApiResponse with the provided details
     */
    public static <T> ApiResponse<T> error(String message, String errorCode, T data) {
        return new ApiResponse<>(false, message, data, errorCode);
    }
    
    /**
     * Determines if this response represents an error
     * 
     * @return true if this is an error response, false otherwise
     */
    public boolean isError() {
        return !success;
    }
    
    /**
     * TODO: Add support for additional metadata in the response
     */
}