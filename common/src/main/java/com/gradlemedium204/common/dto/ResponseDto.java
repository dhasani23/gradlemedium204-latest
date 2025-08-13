package com.gradlemedium204.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Standard response DTO for all REST API endpoints.
 * Extends ApiResponse to provide a consistent response format across the application.
 * 
 * @param <T> The type of data payload in the response
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseDto<T> extends ApiResponse<T> {

    /**
     * HTTP status code for the response
     */
    private int statusCode;
    
    /**
     * Request trace identifier for logging and debugging
     */
    private String requestId;

    /**
     * Default constructor
     */
    public ResponseDto() {
        super();
    }

    /**
     * Parameterized constructor
     * 
     * @param success Indicates if the operation was successful
     * @param message Human-readable message
     * @param data Response payload
     * @param errorCode Error code in case of failure
     * @param statusCode HTTP status code
     */
    public ResponseDto(boolean success, String message, T data, String errorCode, int statusCode) {
        super(success, message, data, errorCode);
        this.statusCode = statusCode;
        this.requestId = generateRequestId();
    }

    /**
     * Creates a successful response with provided data and status code
     * 
     * @param data Response payload
     * @param statusCode HTTP status code
     * @param <T> Type of the payload
     * @return A successful ResponseDto containing the provided data
     */
    public static <T> ResponseDto<T> success(T data, int statusCode) {
        return new ResponseDto<>(true, "Operation successful", data, null, statusCode);
    }

    /**
     * Creates a successful response with provided data, message and status code
     * 
     * @param data Response payload
     * @param message Custom success message
     * @param statusCode HTTP status code
     * @param <T> Type of the payload
     * @return A successful ResponseDto containing the provided data and message
     */
    public static <T> ResponseDto<T> success(T data, String message, int statusCode) {
        return new ResponseDto<>(true, message, data, null, statusCode);
    }

    /**
     * Creates an error response with provided message, error code and status code
     * 
     * @param message Error message describing what went wrong
     * @param errorCode Specific error code for the failure
     * @param statusCode HTTP status code
     * @param <T> Type parameter for generic compatibility
     * @return An error ResponseDto with the provided details
     */
    public static <T> ResponseDto<T> error(String message, String errorCode, int statusCode) {
        return new ResponseDto<>(false, message, null, errorCode, statusCode);
    }

    /**
     * Creates an error response with provided message, error code, data and status code
     * 
     * @param message Error message describing what went wrong
     * @param errorCode Specific error code for the failure
     * @param data Optional data to include with the error response
     * @param statusCode HTTP status code
     * @param <T> Type parameter for the payload
     * @return An error ResponseDto with the provided details
     */
    public static <T> ResponseDto<T> error(String message, String errorCode, T data, int statusCode) {
        return new ResponseDto<>(false, message, data, errorCode, statusCode);
    }
    
    /**
     * Generates a unique request identifier for tracing
     * 
     * @return A unique request identifier string
     */
    private String generateRequestId() {
        return "REQ-" + System.currentTimeMillis() + "-" + Math.abs(java.util.UUID.randomUUID().getLeastSignificantBits() % 10000);
    }
    
    /**
     * Sets the timestamp for the response
     * 
     * @param timestamp The timestamp to set
     */
    @Override
    public void setTimestamp(LocalDateTime timestamp) {
        super.setTimestamp(timestamp);
    }
    
    /**
     * TODO: Add support for pagination metadata for collection responses
     */
}