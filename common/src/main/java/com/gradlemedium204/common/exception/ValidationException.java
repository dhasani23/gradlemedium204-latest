package com.gradlemedium204.common.exception;

import lombok.Getter;
import java.util.ArrayList;
import java.util.List;
import com.gradlemedium204.common.dto.ValidationError;

/**
 * Exception thrown for validation errors with detailed field-level error information.
 * 
 * This exception is used when input validation fails and provides structured information
 * about the specific validation failures that occurred, including the field name,
 * the rejected value, and a descriptive message for each validation error.
 */
@Getter
public class ValidationException extends BusinessException {

    private static final long serialVersionUID = 1L;
    private static final String DEFAULT_ERROR_CODE = "VALIDATION_ERROR";
    
    /**
     * List of validation errors with field-specific details
     */
    private List<ValidationError> validationErrors;
    
    /**
     * Constructor with message and validation errors
     *
     * @param message error message describing the validation failure
     * @param validationErrors list of specific validation errors
     */
    public ValidationException(String message, List<ValidationError> validationErrors) {
        super(DEFAULT_ERROR_CODE, message);
        this.validationErrors = validationErrors != null ? validationErrors : new ArrayList<>();
        
        // Add count of validation errors to context for logging/debugging
        addContext("validationErrorCount", this.validationErrors.size());
        
        // Add first few validation messages to context for quick debugging
        if (!this.validationErrors.isEmpty()) {
            StringBuilder errorSummary = new StringBuilder();
            int count = Math.min(3, this.validationErrors.size());
            for (int i = 0; i < count; i++) {
                ValidationError error = this.validationErrors.get(i);
                errorSummary.append(error.getField())
                            .append(": ")
                            .append(error.getMessage());
                if (i < count - 1) {
                    errorSummary.append("; ");
                }
            }
            if (this.validationErrors.size() > 3) {
                errorSummary.append(" (and ").append(this.validationErrors.size() - 3).append(" more)");
            }
            addContext("validationSummary", errorSummary.toString());
        }
    }
    
    /**
     * Constructor with just a message
     *
     * @param message error message describing the validation failure
     */
    public ValidationException(String message) {
        this(message, new ArrayList<>());
    }
    
    /**
     * Adds a validation error to the exception
     *
     * @param field name of the field with validation error
     * @param rejectedValue the value that was rejected
     * @param message description of the validation error
     */
    public void addValidationError(String field, Object rejectedValue, String message) {
        if (validationErrors == null) {
            validationErrors = new ArrayList<>();
        }
        
        ValidationError error = ValidationError.of(field, rejectedValue, message);
        validationErrors.add(error);
        
        // Update context information
        addContext("validationErrorCount", validationErrors.size());
        
        // FIXME: Consider a more efficient way to update the validation summary in the context
        if (validationErrors.size() <= 3) {
            StringBuilder errorSummary = new StringBuilder();
            for (int i = 0; i < validationErrors.size(); i++) {
                ValidationError ve = validationErrors.get(i);
                errorSummary.append(ve.getField())
                            .append(": ")
                            .append(ve.getMessage());
                if (i < validationErrors.size() - 1) {
                    errorSummary.append("; ");
                }
            }
            addContext("validationSummary", errorSummary.toString());
        }
    }
    
    /**
     * Creates a new validation exception with a single validation error
     * 
     * @param message general validation error message
     * @param field name of the field with validation error
     * @param rejectedValue the value that was rejected
     * @param errorMessage specific error message for this field
     * @return a new ValidationException instance
     */
    public static ValidationException forField(String message, String field, 
                                             Object rejectedValue, String errorMessage) {
        ValidationException exception = new ValidationException(message);
        exception.addValidationError(field, rejectedValue, errorMessage);
        return exception;
    }
    
    /**
     * Returns true if this exception has any validation errors
     *
     * @return true if validation errors exist, false otherwise
     */
    public boolean hasErrors() {
        return validationErrors != null && !validationErrors.isEmpty();
    }
    
    /**
     * Returns the count of validation errors
     *
     * @return the number of validation errors
     */
    public int getErrorCount() {
        return validationErrors != null ? validationErrors.size() : 0;
    }
    
    // TODO: Add methods to filter validation errors by field pattern
    // TODO: Add support for nested field validation (e.g., "address.street")
}