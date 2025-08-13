package com.gradlemedium204.common.enums;

/**
 * Enumeration defining different entity types in the system.
 * 
 * This enum represents the various types of entities that exist within the application.
 * It provides a centralized way to categorize entities and includes utility methods for
 * converting between string representations and enum values, and obtaining human-readable
 * display names.
 *
 * @author gradlemedium204
 * @version 1.0
 */
public enum EntityType {
    /**
     * User entity type
     */
    USER("User"),
    
    /**
     * Product entity type
     */
    PRODUCT("Product"),
    
    /**
     * Order entity type
     */
    ORDER("Order"),
    
    /**
     * Notification entity type
     */
    NOTIFICATION("Notification"),
    
    /**
     * Category entity type
     */
    CATEGORY("Category");
    
    private final String displayName;
    
    /**
     * Constructor for EntityType enum
     * 
     * @param displayName the human-readable display name for the entity type
     */
    EntityType(String displayName) {
        this.displayName = displayName;
    }
    
    /**
     * Returns the human-readable display name for the entity type
     *
     * @return the display name of the entity type
     */
    public String getDisplayName() {
        return this.displayName;
    }
    
    /**
     * Converts a string value to the corresponding EntityType enum
     *
     * @param value the string representation of the entity type
     * @return the corresponding EntityType enum value, or null if not found
     * @throws IllegalArgumentException if the provided value doesn't match any EntityType
     */
    public static EntityType fromString(String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Entity type value cannot be null or empty");
        }
        
        try {
            // Try direct mapping to enum constant
            return EntityType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // If direct mapping fails, try matching by display name
            for (EntityType type : EntityType.values()) {
                if (type.getDisplayName().equalsIgnoreCase(value)) {
                    return type;
                }
            }
            
            // FIXME: Consider adding fuzzy matching for common misspellings
            
            // If no match found, throw exception with helpful message
            throw new IllegalArgumentException("Invalid entity type: " + value + 
                ". Valid values are: " + getValidValuesAsString());
        }
    }
    
    /**
     * Returns a string containing all valid EntityType values
     * 
     * @return comma-separated list of valid EntityType values
     */
    private static String getValidValuesAsString() {
        StringBuilder builder = new StringBuilder();
        EntityType[] values = EntityType.values();
        
        for (int i = 0; i < values.length; i++) {
            builder.append(values[i].name());
            if (i < values.length - 1) {
                builder.append(", ");
            }
        }
        
        return builder.toString();
    }
    
    /**
     * Checks if the entity type is a core business entity
     * 
     * @return true if the entity type is a core business entity (USER, PRODUCT, ORDER)
     */
    public boolean isCoreEntity() {
        return this == USER || this == PRODUCT || this == ORDER;
    }
    
    /**
     * Safely attempts to convert a string to EntityType
     * 
     * @param value the string value to convert
     * @return the corresponding EntityType or null if conversion fails
     */
    public static EntityType safeFromString(String value) {
        try {
            return fromString(value);
        } catch (IllegalArgumentException e) {
            // TODO: Add logging for failed conversions
            return null;
        }
    }
}