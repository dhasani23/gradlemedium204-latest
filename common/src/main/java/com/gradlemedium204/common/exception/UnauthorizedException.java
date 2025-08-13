package com.gradlemedium204.common.exception;

import lombok.Getter;

/**
 * Exception thrown for unauthorized access attempts with detailed context information.
 * This exception captures information about the user, resource, and action involved
 * in the unauthorized access attempt to provide comprehensive security audit information.
 */
@Getter
public class UnauthorizedException extends BusinessException {
    
    private static final String DEFAULT_ERROR_CODE = "UNAUTHORIZED_ACCESS";
    
    /**
     * ID of the user attempting unauthorized access
     */
    private final String userId;
    
    /**
     * Resource that the user tried to access
     */
    private final String resource;
    
    /**
     * Action that the user tried to perform
     */
    private final String action;
    
    /**
     * Constructor with message.
     *
     * @param message detailed error message
     */
    public UnauthorizedException(String message) {
        super(DEFAULT_ERROR_CODE, message);
        this.userId = null;
        this.resource = null;
        this.action = null;
    }
    
    /**
     * Constructor with user ID, resource, and action.
     * This constructor creates a detailed error message based on the provided parameters
     * and also stores them as individual fields for programmatic access.
     *
     * @param userId ID of the user attempting unauthorized access
     * @param resource Resource that the user tried to access
     * @param action Action that the user tried to perform
     */
    public UnauthorizedException(String userId, String resource, String action) {
        super(DEFAULT_ERROR_CODE, 
              String.format("User '%s' is not authorized to perform action '%s' on resource '%s'", 
                           userId, action, resource));
        this.userId = userId;
        this.resource = resource;
        this.action = action;
        
        // Add context information for better debugging and audit logging
        addContext("userId", userId);
        addContext("resource", resource);
        addContext("action", action);
    }
    
    @Override
    public String toString() {
        return String.format("UnauthorizedException[errorCode=%s, userId=%s, resource=%s, action=%s, message=%s]",
                getErrorCode(), userId, resource, action, getMessage());
    }
    
    // TODO: Add support for permission-based context to explain why access was denied
    // FIXME: Consider adding timestamp to track when unauthorized access was attempted
}