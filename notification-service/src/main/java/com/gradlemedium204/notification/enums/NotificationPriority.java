package com.gradlemedium204.notification.enums;

/**
 * Enumeration defining notification priority levels for queue processing.
 * Each priority level affects how notifications are queued, scheduled, and retried.
 * 
 * @author gradlemedium204-notification-service
 * @version 1.0
 */
public enum NotificationPriority {

    /**
     * Low priority notifications processed during off-peak hours.
     * These notifications have the lowest queue weight and highest retry tolerance.
     */
    LOW(1, 5),
    
    /**
     * Standard priority notifications processed in regular queue.
     * These notifications have normal queue weight and standard retry behavior.
     */
    NORMAL(5, 3),
    
    /**
     * High priority notifications processed with expedited handling.
     * These notifications are processed before normal priority items with moderate retry attempts.
     */
    HIGH(10, 2),
    
    /**
     * Urgent notifications requiring immediate processing.
     * These notifications receive the highest processing priority with minimal retries.
     */
    URGENT(20, 1);
    
    private final int queueWeight;
    private final int maxRetryAttempts;
    
    /**
     * Constructor for NotificationPriority enum.
     * 
     * @param queueWeight The numerical weight determining processing priority in the queue
     * @param maxRetryAttempts Maximum number of retry attempts allowed for this priority level
     */
    NotificationPriority(int queueWeight, int maxRetryAttempts) {
        this.queueWeight = queueWeight;
        this.maxRetryAttempts = maxRetryAttempts;
    }
    
    /**
     * Get the numerical weight for queue processing priority.
     * Higher weights indicate higher processing priority.
     * 
     * @return The queue weight as an integer
     */
    public int getQueueWeight() {
        return queueWeight;
    }
    
    /**
     * Get the maximum retry attempts allowed for this priority level.
     * Lower priority levels typically allow more retry attempts.
     * 
     * @return Maximum number of retry attempts
     */
    public int getMaxRetryAttempts() {
        return maxRetryAttempts;
    }
    
    /**
     * Determine if this priority level requires real-time processing.
     * 
     * @return true if the priority level requires immediate processing, false otherwise
     */
    public boolean isRealTime() {
        // Only URGENT notifications require real-time processing
        return this == URGENT;
    }
    
    /**
     * Calculate the base delay between retry attempts based on priority level.
     * Lower priority notifications use longer delays between retry attempts.
     * 
     * @return Base delay in minutes between retry attempts
     * @todo Consider making this configurable through application properties
     */
    public int getBaseRetryDelayMinutes() {
        switch (this) {
            case LOW:
                return 60; // 1 hour
            case NORMAL:
                return 30; // 30 minutes
            case HIGH:
                return 15; // 15 minutes
            case URGENT:
                return 5;  // 5 minutes
            default:
                // FIXME: This should never happen, but we need a default case
                return 30;
        }
    }
}