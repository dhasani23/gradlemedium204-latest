package com.gradlemedium204.notification.enums;

/**
 * Enumeration defining the status of retry attempts for failed notifications.
 * This enum is used to track the state of notification retry attempts throughout
 * their lifecycle, from scheduling to completion (success, failure, or cancellation).
 */
public enum RetryStatus {
    /**
     * Retry is scheduled for future execution.
     * This state indicates that a retry has been planned and will be attempted
     * at the next scheduled time.
     */
    SCHEDULED,
    
    /**
     * Retry attempt is currently in progress.
     * The system is actively trying to process the notification again.
     */
    IN_PROGRESS,
    
    /**
     * Retry attempt succeeded.
     * The notification was successfully processed on a retry attempt.
     */
    SUCCEEDED,
    
    /**
     * Retry attempt failed.
     * The retry was attempted but encountered an error.
     * May be eligible for another retry depending on configuration.
     */
    FAILED,
    
    /**
     * Maximum retry attempts reached.
     * The system has tried the maximum allowed number of times and will not
     * attempt further retries.
     */
    EXHAUSTED,
    
    /**
     * Retry was cancelled.
     * The retry was manually or automatically cancelled before completion.
     */
    CANCELLED;
    
    /**
     * Check if the retry status represents a final state.
     * Final states are those from which no further automatic transitions occur.
     *
     * @return true if this is a final retry state, false otherwise
     */
    public boolean isFinalState() {
        // The final states are those that indicate completion of the retry process,
        // either successfully or unsuccessfully
        switch (this) {
            case SUCCEEDED:
            case EXHAUSTED:
            case CANCELLED:
                return true;
            default:
                return false;
        }
    }
    
    /**
     * Check if next retry can be scheduled from this status.
     * This determines if the current status allows for scheduling another retry attempt.
     *
     * @return true if another retry attempt can be scheduled from this state, false otherwise
     */
    public boolean canScheduleNext() {
        // Only FAILED status allows scheduling of another retry
        // Other statuses either don't need retries (SUCCEEDED) or don't allow them
        // (EXHAUSTED, CANCELLED)
        switch (this) {
            case FAILED:
                return true;
            case SCHEDULED:
            case IN_PROGRESS:
            case SUCCEEDED:
            case EXHAUSTED:
            case CANCELLED:
            default:
                return false;
        }
        
        // TODO: Consider whether IN_PROGRESS should transition to SCHEDULED in case of
        // temporary system interruptions (like service restart)
        
        // FIXME: Current implementation doesn't account for partial success scenarios
        // where a notification was partially delivered and might need specialized handling
    }
}