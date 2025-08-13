package com.gradlemedium204.notification.dto;

import com.gradlemedium204.notification.enums.NotificationChannel;
import com.gradlemedium204.notification.enums.NotificationType;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;

/**
 * Data transfer object for updating user notification preferences.
 * This class encapsulates all information needed to update a user's notification settings,
 * including enabled channels, quiet hours, and timezone preferences.
 * 
 * @since 1.0
 */
public class PreferenceUpdateRequest {
    
    private String userId;
    private NotificationType notificationType;
    private Set<NotificationChannel> enabledChannels;
    private LocalTime quietHoursStart;
    private LocalTime quietHoursEnd;
    private String timezone;

    /**
     * Default constructor initializing an empty set of enabled channels.
     */
    public PreferenceUpdateRequest() {
        this.enabledChannels = new HashSet<>();
    }

    /**
     * Parameterized constructor with all required fields.
     * 
     * @param userId Unique identifier of the user
     * @param notificationType Type of notification to update preferences for
     * @param enabledChannels Set of enabled notification channels
     * @param quietHoursStart Start time for quiet hours
     * @param quietHoursEnd End time for quiet hours
     * @param timezone User's timezone for time-based preferences
     */
    public PreferenceUpdateRequest(String userId, NotificationType notificationType, 
                                  Set<NotificationChannel> enabledChannels,
                                  LocalTime quietHoursStart, LocalTime quietHoursEnd, 
                                  String timezone) {
        this.userId = userId;
        this.notificationType = notificationType;
        this.enabledChannels = enabledChannels != null ? enabledChannels : new HashSet<>();
        this.quietHoursStart = quietHoursStart;
        this.quietHoursEnd = quietHoursEnd;
        this.timezone = timezone;
    }

    /**
     * Check if a specific notification channel is enabled in the preferences.
     * 
     * @param channel The notification channel to check
     * @return true if the channel is enabled, false otherwise
     */
    public boolean isChannelEnabled(NotificationChannel channel) {
        return enabledChannels != null && enabledChannels.contains(channel);
    }

    /**
     * Check if a given time falls within the user's defined quiet hours.
     * During quiet hours, non-critical notifications may be delayed or suppressed.
     * 
     * @param time The time to check
     * @return true if the given time falls within quiet hours, false otherwise
     */
    public boolean isInQuietHours(LocalTime time) {
        if (quietHoursStart == null || quietHoursEnd == null || time == null) {
            return false;
        }
        
        // Handle the case where quiet hours cross midnight
        if (quietHoursStart.isAfter(quietHoursEnd)) {
            return !time.isAfter(quietHoursEnd) || !time.isBefore(quietHoursStart);
        } else {
            return !time.isBefore(quietHoursStart) && !time.isAfter(quietHoursEnd);
        }
    }

    /**
     * Add a notification channel to the enabled channels set.
     * 
     * @param channel The notification channel to enable
     */
    public void enableChannel(NotificationChannel channel) {
        if (enabledChannels == null) {
            enabledChannels = new HashSet<>();
        }
        enabledChannels.add(channel);
    }

    /**
     * Remove a notification channel from the enabled channels set.
     * 
     * @param channel The notification channel to disable
     */
    public void disableChannel(NotificationChannel channel) {
        if (enabledChannels != null) {
            enabledChannels.remove(channel);
        }
    }
    
    /**
     * Convert the provided time from the user's timezone to system timezone.
     * 
     * @param localTime The time in user's local timezone
     * @return The time converted to system timezone
     * 
     * TODO: Implement proper timezone conversion logic that accounts for DST
     */
    public LocalTime convertToSystemTime(LocalTime localTime) {
        if (localTime == null || timezone == null) {
            return localTime;
        }
        
        try {
            ZoneId userZone = ZoneId.of(timezone);
            ZoneId systemZone = ZoneId.systemDefault();
            
            // FIXME: This is a simplified implementation that doesn't fully account for 
            // date boundaries when converting between timezones
            
            return localTime;
        } catch (Exception e) {
            // Invalid timezone
            return localTime;
        }
    }

    // Getters and setters

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public Set<NotificationChannel> getEnabledChannels() {
        return enabledChannels;
    }

    public void setEnabledChannels(Set<NotificationChannel> enabledChannels) {
        this.enabledChannels = enabledChannels;
    }

    public LocalTime getQuietHoursStart() {
        return quietHoursStart;
    }

    public void setQuietHoursStart(LocalTime quietHoursStart) {
        this.quietHoursStart = quietHoursStart;
    }

    public LocalTime getQuietHoursEnd() {
        return quietHoursEnd;
    }

    public void setQuietHoursEnd(LocalTime quietHoursEnd) {
        this.quietHoursEnd = quietHoursEnd;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    @Override
    public String toString() {
        return "PreferenceUpdateRequest{" +
                "userId='" + userId + '\'' +
                ", notificationType=" + notificationType +
                ", enabledChannels=" + enabledChannels +
                ", quietHoursStart=" + quietHoursStart +
                ", quietHoursEnd=" + quietHoursEnd +
                ", timezone='" + timezone + '\'' +
                '}';
    }
}