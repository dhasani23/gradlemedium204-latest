package com.gradlemedium204.common.enums;

/**
 * Generic status enumeration for entities with ACTIVE, INACTIVE, DELETED states.
 * 
 * This enum represents the possible statuses that an entity can have in the system.
 * It is used across all domain entities to maintain consistency in status representation
 * and provides utility methods to check specific status conditions.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public enum Status {
    /**
     * Entity is active and available for normal operations
     */
    ACTIVE,
    
    /**
     * Entity is inactive but not deleted, temporarily unavailable for operations
     */
    INACTIVE,
    
    /**
     * Entity is marked as deleted (soft delete)
     */
    DELETED;
    
    /**
     * Checks if the status is ACTIVE
     *
     * @return true if the status is ACTIVE, false otherwise
     */
    public boolean isActive() {
        return this == ACTIVE;
    }
    
    /**
     * Checks if the status is DELETED
     *
     * @return true if the status is DELETED, false otherwise
     */
    public boolean isDeleted() {
        return this == DELETED;
    }
    
    /**
     * Checks if the entity is usable (not deleted)
     * 
     * @return true if the status is not DELETED, false otherwise
     */
    public boolean isUsable() {
        return this != DELETED;
    }
    
    /**
     * Checks if the entity is available for normal operations
     * 
     * @return true if the status is ACTIVE, false otherwise
     * @see #isActive()
     */
    public boolean isAvailable() {
        return isActive();
    }
    
    // TODO: Add methods to handle status transitions with validation logic
    
    /**
     * Converts a string to Status enum safely
     *
     * @param statusStr the string representation of status
     * @return the corresponding Status enum value, or INACTIVE if invalid or null
     */
    public static Status fromString(String statusStr) {
        if (statusStr == null) {
            return INACTIVE; // Default fallback
        }
        
        try {
            return Status.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            // FIXME: Consider throwing an exception or logging a warning for invalid status values
            return INACTIVE; // Default fallback for invalid status
        }
    }
}