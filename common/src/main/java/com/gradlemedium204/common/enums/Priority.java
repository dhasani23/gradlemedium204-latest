package com.gradlemedium204.common.enums;

/**
 * Enumeration representing priority levels within the system.
 * Priorities are ordered from lowest to highest: LOW, MEDIUM, HIGH, CRITICAL.
 * Each priority has a corresponding numeric level from 1 to 4.
 */
public enum Priority {
    
    /**
     * Low priority level (1) - items with this priority can be handled with normal timing
     */
    LOW(1),
    
    /**
     * Medium priority level (2) - items with this priority should be handled with moderate urgency
     */
    MEDIUM(2),
    
    /**
     * High priority level (3) - items with this priority should be handled with increased urgency
     */
    HIGH(3),
    
    /**
     * Critical priority level (4) - items with this priority require immediate attention
     */
    CRITICAL(4);
    
    private final int level;
    
    /**
     * Constructor for Priority enum
     * 
     * @param level the numeric priority level (1-4)
     */
    Priority(int level) {
        this.level = level;
    }
    
    /**
     * Returns the numeric priority level
     * 
     * @return an integer representing the priority level (1-4)
     */
    public int getLevel() {
        return level;
    }
    
    /**
     * Checks if this priority is higher than another priority
     * 
     * @param other the other Priority to compare against
     * @return true if this priority is higher than the other priority, false otherwise
     */
    public boolean isHigherThan(Priority other) {
        if (other == null) {
            // TODO: Consider if null should return true or throw an exception
            return true;
        }
        return this.level > other.level;
    }
    
    /**
     * Gets a Priority enum value from a numeric level
     * 
     * @param level the numeric priority level
     * @return the corresponding Priority enum value or null if no matching priority
     */
    public static Priority fromLevel(int level) {
        for (Priority priority : Priority.values()) {
            if (priority.level == level) {
                return priority;
            }
        }
        
        // FIXME: Consider throwing an IllegalArgumentException instead of returning null
        return null;
    }
    
    /**
     * Returns a string representation of the priority level
     * 
     * @return a string representation including the name and numeric level
     */
    @Override
    public String toString() {
        return name() + " (" + level + ")";
    }
}