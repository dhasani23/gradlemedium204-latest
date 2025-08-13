package com.gradlemedium204.notification.enums;

/**
 * Enumeration defining the available notification delivery channels
 * within the application. Each channel represents a different medium
 * through which notifications can be sent to users.
 * 
 * @since 1.0
 */
public enum NotificationChannel {
    /**
     * Email notification channel
     * Suitable for longer, non-urgent messages
     */
    EMAIL("Email", false),
    
    /**
     * SMS notification channel
     * Suitable for short, time-sensitive messages
     */
    SMS("SMS", true),
    
    /**
     * Push notification channel for mobile applications
     * Suitable for real-time alerts to mobile device users
     */
    PUSH("Push Notification", true),
    
    /**
     * In-application notification channel
     * Displayed to users while they are actively using the application
     */
    IN_APP("In-App Notification", true);
    
    private final String displayName;
    private final boolean realTime;
    
    /**
     * Constructor for NotificationChannel enum
     * 
     * @param displayName the human-readable display name for the channel
     * @param realTime indicates if the channel supports real-time delivery
     */
    NotificationChannel(String displayName, boolean realTime) {
        this.displayName = displayName;
        this.realTime = realTime;
    }
    
    /**
     * Get the human-readable display name for the channel
     * 
     * @return the display name of the notification channel
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if the channel supports real-time delivery
     * 
     * @return true if the channel supports real-time delivery, false otherwise
     */
    public boolean isRealTime() {
        return realTime;
    }
    
    /**
     * Find the appropriate channel based on user preferences and message urgency
     * 
     * TODO: Implement logic to determine the best channel based on
     * user preferences, message content, and urgency level
     * 
     * @param urgent whether the message is urgent
     * @param userHasMobileApp whether the user has installed the mobile app
     * @return the most appropriate notification channel
     */
    public static NotificationChannel findAppropriateChannel(boolean urgent, boolean userHasMobileApp) {
        // FIXME: This is a simplified implementation and needs more sophisticated logic
        if (urgent) {
            if (userHasMobileApp) {
                return PUSH;
            } else {
                return SMS;
            }
        } else {
            return EMAIL;
        }
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}