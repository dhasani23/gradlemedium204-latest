package com.gradlemedium204.common.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Validation error detail object containing field name, rejected value, and error message.
 * Used for returning detailed validation errors in API responses.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidationError {

    /**
     * Name of the field that failed validation
     */
    private String field;
    
    /**
     * The value that was rejected during validation
     */
    private Object rejectedValue;
    
    /**
     * Validation error message
     */
    private String message;
    
    /**
     * Creates a validation error with field, rejected value, and message
     *
     * @param field Name of the field with validation error
     * @param rejectedValue Value that failed validation
     * @param message Descriptive error message
     * @return ValidationError instance
     */
    public static ValidationError of(String field, Object rejectedValue, String message) {
        return new ValidationError(field, rejectedValue, message);
    }
}