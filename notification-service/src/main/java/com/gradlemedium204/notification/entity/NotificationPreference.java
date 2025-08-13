package com.gradlemedium204.notification.entity;

import com.gradlemedium204.notification.enums.NotificationChannel;
import com.gradlemedium204.notification.enums.NotificationType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Entity representing user notification preferences including enabled channels,
 * quiet hours, and general notification settings.
 * 
 * This entity allows users to customize how, when, and which notifications they 
 * receive across different channels.
 */
@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false)
    private NotificationType notificationType;

    /**
     * JSON string representation of enabled notification channels.
     * This field stores a serialized set of NotificationChannel enum values.
     */
    @Column(name = "enabled_channels")
    private String enabledChannels;

    @Column(name = "is_enabled", nullable = false)
    private boolean isEnabled = true;

    @Column(name = "quiet_hours_start")
    private LocalTime quietHoursStart;

    @Column(name = "quiet_hours_end")
    private LocalTime quietHoursEnd;

    @Column(name = "timezone")
    private String timezone;

    @Column(name = "frequency")
    private String frequency;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Default constructor required by JPA.
     */
    public NotificationPreference() {
    }

    /**
     * Create a new notification preference with default settings.
     * 
     * @param userId the ID of the user
     * @param notificationType the type of notification
     */
    public NotificationPreference(String userId, NotificationType notificationType) {
        this.userId = userId;
        this.notificationType = notificationType;
        this.isEnabled = true;

        // Enable the default channel for this notification type
        Set<NotificationChannel> channels = new HashSet<>();
        channels.add(notificationType.getDefaultChannel());
        try {
            this.enabledChannels = OBJECT_MAPPER.writeValueAsString(
                channels.stream()
                    .map(Enum::name)
                    .collect(Collectors.toSet())
            );
        } catch (JsonProcessingException e) {
            // FIXME: Better exception handling strategy needed
            throw new RuntimeException("Error serializing notification channels", e);
        }

        // Set reasonable defaults for quiet hours (10 PM - 7 AM)
        this.quietHoursStart = LocalTime.of(22, 0);
        this.quietHoursEnd = LocalTime.of(7, 0);
        this.timezone = ZoneId.systemDefault().getId();
        this.frequency = "IMMEDIATE";
    }

    /**
     * Check if a specific notification channel is enabled for this preference.
     * 
     * @param channel the channel to check
     * @return true if the channel is enabled, false otherwise
     */
    public boolean isChannelEnabled(NotificationChannel channel) {
        if (!isEnabled) {
            return false;
        }

        try {
            Set<String> channels = deserializeChannels();
            return channels.contains(channel.name());
        } catch (JsonProcessingException e) {
            // TODO: Add proper logging
            return false;
        }
    }

    /**
     * Check if the current time is within quiet hours in the user's timezone.
     * During quiet hours, non-urgent notifications should be delayed.
     * 
     * @param time the time to check (in the user's timezone)
     * @return true if the time is within quiet hours, false otherwise
     */
    public boolean isInQuietHours(LocalTime time) {
        if (quietHoursStart == null || quietHoursEnd == null) {
            return false;
        }

        // Handle the case where quiet hours span across midnight
        if (quietHoursStart.isAfter(quietHoursEnd)) {
            return !time.isAfter(quietHoursEnd) || !time.isBefore(quietHoursStart);
        } else {
            return !time.isBefore(quietHoursStart) && !time.isAfter(quietHoursEnd);
        }
    }

    /**
     * Update the set of enabled channels for this notification preference.
     * 
     * @param channels the new set of channels to enable
     * @throws JsonProcessingException if there's an error serializing the channels
     */
    public void updateChannels(Set<NotificationChannel> channels) throws JsonProcessingException {
        if (channels == null) {
            channels = Collections.emptySet();
        }

        this.enabledChannels = OBJECT_MAPPER.writeValueAsString(
            channels.stream()
                .map(Enum::name)
                .collect(Collectors.toSet())
        );
    }

    /**
     * Deserialize the enabled channels from the JSON string.
     * 
     * @return set of channel names that are enabled
     * @throws JsonProcessingException if there's an error deserializing the channels
     */
    private Set<String> deserializeChannels() throws JsonProcessingException {
        if (enabledChannels == null || enabledChannels.isEmpty()) {
            return Collections.emptySet();
        }
        return OBJECT_MAPPER.readValue(enabledChannels, new TypeReference<Set<String>>() {});
    }

    /**
     * Get the set of enabled NotificationChannel enums.
     * 
     * @return set of enabled NotificationChannel enums
     */
    public Set<NotificationChannel> getEnabledChannels() {
        try {
            Set<String> channelNames = deserializeChannels();
            return channelNames.stream()
                .map(name -> {
                    try {
                        return NotificationChannel.valueOf(name);
                    } catch (IllegalArgumentException e) {
                        // FIXME: Log invalid channel names stored in the database
                        return null;
                    }
                })
                .filter(channel -> channel != null)
                .collect(Collectors.toSet());
        } catch (JsonProcessingException e) {
            // TODO: Add proper logging
            return Collections.emptySet();
        }
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getEnabledChannelsJson() {
        return enabledChannels;
    }

    public void setEnabledChannelsJson(String enabledChannels) {
        this.enabledChannels = enabledChannels;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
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

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "NotificationPreference{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", notificationType=" + notificationType +
                ", isEnabled=" + isEnabled +
                ", frequency='" + frequency + '\'' +
                '}';
    }
}