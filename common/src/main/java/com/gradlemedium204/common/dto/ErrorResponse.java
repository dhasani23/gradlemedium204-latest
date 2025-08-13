package com.gradlemedium204.common.dto;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Standard error response object containing error code, message, timestamp, and validation details.
 * Used across the application to provide consistent error reporting in API responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    /**
     * Unique error code identifying the type of error
     */
    private String errorCode;
    
    /**
     * Human-readable error message
     */
    private String message;
    
    /**
     * Timestamp when the error occurred
     */
    private LocalDateTime timestamp;
    
    /**
     * Request path where the error occurred
     */
    private String path;
    
    /**
     * List of field validation errors
     */
    @Builder.Default
    private List<ValidationError> validationErrors = new ArrayList<>();
    
    /**
     * Additional context information for the error
     */
    @Builder.Default
    private Map<String, Object> context = new HashMap<>();

    /**
     * Creates an error response with code and message.
     * Sets the timestamp to current time.
     *
     * @param errorCode Unique error code identifying the type of error
     * @param message Human-readable error message
     * @return New ErrorResponse instance
     */
    public static ErrorResponse of(String errorCode, String message) {
        return ErrorResponse.builder()
                .errorCode(errorCode)
                .message(message)
                .timestamp(LocalDateTime.now())
                .validationErrors(Collections.emptyList())
                .context(new HashMap<>())
                .build();
    }

    /**
     * Creates an error response with code, message, and path.
     * Sets the timestamp to current time.
     *
     * @param errorCode Unique error code identifying the type of error
     * @param message Human-readable error message
     * @param path Request path where the error occurred
     * @return New ErrorResponse instance
     */
    public static ErrorResponse of(String errorCode, String message, String path) {
        return ErrorResponse.builder()
                .errorCode(errorCode)
                .message(message)
                .path(path)
                .timestamp(LocalDateTime.now())
                .validationErrors(Collections.emptyList())
                .context(new HashMap<>())
                .build();
    }

    /**
     * Creates a copy of this error response with the given validation errors.
     *
     * @param validationErrors List of field validation errors
     * @return New ErrorResponse instance with validation errors
     */
    public ErrorResponse withValidationErrors(List<ValidationError> validationErrors) {
        return ErrorResponse.builder()
                .errorCode(this.errorCode)
                .message(this.message)
                .timestamp(this.timestamp)
                .path(this.path)
                .context(this.context)
                .validationErrors(validationErrors != null ? validationErrors : Collections.emptyList())
                .build();
    }
    
    /**
     * Adds context information to the error response.
     *
     * @param key Context key
     * @param value Context value
     * @return This ErrorResponse instance for method chaining
     */
    public ErrorResponse addContext(String key, Object value) {
        if (key != null) {
            if (this.context == null) {
                this.context = new HashMap<>();
            }
            this.context.put(key, value);
        }
        return this;
    }

    /**
     * Adds a single validation error to the list.
     *
     * @param validationError The validation error to add
     * @return This ErrorResponse instance for method chaining
     */
    public ErrorResponse addValidationError(ValidationError validationError) {
        if (validationError != null) {
            if (this.validationErrors == null) {
                this.validationErrors = new ArrayList<>();
            }
            this.validationErrors.add(validationError);
        }
        return this;
    }

    /**
     * Checks if this error response contains validation errors.
     *
     * @return true if there are validation errors, false otherwise
     */
    public boolean hasValidationErrors() {
        return validationErrors != null && !validationErrors.isEmpty();
    }
}