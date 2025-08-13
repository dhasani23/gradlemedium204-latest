package com.gradlemedium204.common.exception;

import lombok.Getter;

/**
 * Exception thrown when a requested resource is not found in the system.
 * This exception provides detailed information about the type and identifier
 * of the resource that could not be found.
 */
@Getter
public class ResourceNotFoundException extends BusinessException {

    /**
     * Type of resource that was not found (e.g., "Product", "User", "Order")
     */
    private final String resourceType;
    
    /**
     * Identifier of the resource that was not found (e.g., ID, code, or unique name)
     */
    private final String resourceId;

    /**
     * Error code used for resource not found exceptions
     */
    private static final String ERROR_CODE = "RESOURCE_NOT_FOUND";

    /**
     * Constructs a new ResourceNotFoundException with the specified resource type and ID.
     * Uses a default error message format.
     *
     * @param resourceType type of resource that was not found
     * @param resourceId identifier of the resource that was not found
     */
    public ResourceNotFoundException(String resourceType, String resourceId) {
        super(ERROR_CODE, formatDefaultMessage(resourceType, resourceId));
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        
        // Add context information to help with debugging
        addContext("resourceType", resourceType);
        addContext("resourceId", resourceId);
    }

    /**
     * Constructs a new ResourceNotFoundException with a custom message and specified resource type and ID.
     *
     * @param message custom error message
     * @param resourceType type of resource that was not found
     * @param resourceId identifier of the resource that was not found
     */
    public ResourceNotFoundException(String message, String resourceType, String resourceId) {
        super(ERROR_CODE, message);
        this.resourceType = resourceType;
        this.resourceId = resourceId;
        
        // Add context information to help with debugging
        addContext("resourceType", resourceType);
        addContext("resourceId", resourceId);
    }
    
    /**
     * Creates a default error message based on the resource type and ID.
     *
     * @param resourceType type of resource that was not found
     * @param resourceId identifier of the resource that was not found
     * @return formatted error message
     */
    private static String formatDefaultMessage(String resourceType, String resourceId) {
        return String.format("%s with id '%s' not found", resourceType, resourceId);
    }
    
    @Override
    public String toString() {
        return String.format("ResourceNotFoundException[resourceType=%s, resourceId=%s, message=%s]",
                resourceType, resourceId, getMessage());
    }
    
    // TODO: Consider adding support for composite resource identifiers (e.g., parent/child relationships)
    // TODO: Add methods to support resource path information for hierarchical resources
}