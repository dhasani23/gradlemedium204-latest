package com.gradlemedium204.common.config;

import com.gradlemedium204.common.dto.ErrorResponse;
import com.gradlemedium204.common.dto.ValidationError;
import com.gradlemedium204.common.exception.BusinessException;
import com.gradlemedium204.common.exception.ResourceNotFoundException;
import com.gradlemedium204.common.exception.UnauthorizedException;
import com.gradlemedium204.common.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Global exception handler to catch and handle all exceptions across the application
 * with consistent error responses. This class centralizes exception handling for all
 * REST controllers, ensuring a uniform error format is returned to clients.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    /**
     * Handles business exceptions and returns appropriate error response
     * 
     * @param ex The business exception
     * @param request The web request
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleBusinessException(BusinessException ex, WebRequest request) {
        logger.error("Business exception occurred: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
                
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles validation exceptions with field-level error details
     * 
     * @param ex The validation exception
     * @param request The web request
     * @return ResponseEntity with validation error details
     */
    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErrorResponse> handleValidationException(ValidationException ex, WebRequest request) {
        logger.error("Validation exception occurred: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getDescription(false).replace("uri=", ""))
                .validationErrors(ex.getValidationErrors() != null ? ex.getValidationErrors() : new ArrayList<>())
                .build();
                
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles resource not found exceptions
     * 
     * @param ex The resource not found exception
     * @param request The web request
     * @return ResponseEntity with not found error details
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex, WebRequest request) {
        logger.error("Resource not found exception: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
                
        // Add resource type and ID as context information if available
        if (ex.getResourceType() != null) {
            errorResponse.addContext("resourceType", ex.getResourceType());
        }
        if (ex.getResourceId() != null) {
            errorResponse.addContext("resourceId", ex.getResourceId());
        }
                
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handles unauthorized access exceptions
     * 
     * @param ex The unauthorized exception
     * @param request The web request
     * @return ResponseEntity with unauthorized error details
     */
    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<ErrorResponse> handleUnauthorizedException(UnauthorizedException ex, WebRequest request) {
        logger.error("Unauthorized exception: {}", ex.getMessage(), ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
                
        // Add user ID, resource and action as context information if available
        if (ex.getUserId() != null) {
            errorResponse.addContext("userId", ex.getUserId());
        }
        if (ex.getResource() != null) {
            errorResponse.addContext("resource", ex.getResource());
        }
        if (ex.getAction() != null) {
            errorResponse.addContext("action", ex.getAction());
        }
                
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }
    
    /**
     * Handles all other unhandled exceptions
     * 
     * @param ex The generic exception
     * @param request The web request
     * @return ResponseEntity with generic error details
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        logger.error("Unhandled exception occurred: {}", ex.getMessage(), ex);
        
        // For security reasons, don't expose internal error details to clients
        ErrorResponse errorResponse = ErrorResponse.builder()
                .errorCode("SYSTEM_ERROR")
                .message("An unexpected error occurred. Please contact support.")
                .timestamp(LocalDateTime.now())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
        
        // TODO: Add notification mechanism for critical errors
        // FIXME: Consider implementing circuit breaker for cascading failure prevention
                
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}