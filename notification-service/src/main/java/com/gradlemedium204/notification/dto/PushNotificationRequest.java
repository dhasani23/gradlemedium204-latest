package com.gradlemedium204.notification.dto;

import com.gradlemedium204.notification.enums.NotificationChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Specialized data transfer object for push notification requests with mobile platform-specific fields.
 * Extends the base NotificationRequest with additional fields and methods required for push notifications
 * to different mobile platforms (iOS, Android).
 *
 * @author gradlemedium204-notification-service
 * @version 1.0
 */
public class PushNotificationRequest extends NotificationRequest {

    // Platform specific constants
    private static final String IOS_PLATFORM = "iOS";
    private static final String ANDROID_PLATFORM = "Android";
    private static final String HUAWEI_PLATFORM = "Huawei";
    
    // Token validation patterns for different platforms
    private static final Pattern IOS_TOKEN_PATTERN = Pattern.compile("^[0-9a-f]{64}$");
    private static final Pattern ANDROID_TOKEN_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{140,}$");
    
    // Fields specific to push notifications
    private String deviceToken;
    private String platform;
    private Integer badge;
    private String sound;
    private Map<String, Object> customData;
    private String collapseKey;
    private Integer timeToLive;

    /**
     * Default constructor, initializes with PUSH notification channel
     */
    public PushNotificationRequest() {
        super();
        setChannel(NotificationChannel.PUSH);
        this.customData = new HashMap<>();
    }

    /**
     * Validates if the device token format is appropriate for the specified platform
     * 
     * @return true if the device token is valid for the specified platform, false otherwise
     */
    public boolean isValidDeviceToken() {
        if (deviceToken == null || deviceToken.trim().isEmpty()) {
            return false;
        }
        
        if (platform == null) {
            return false;
        }
        
        switch (platform) {
            case IOS_PLATFORM:
                return IOS_TOKEN_PATTERN.matcher(deviceToken).matches();
            case ANDROID_PLATFORM:
                return ANDROID_TOKEN_PATTERN.matcher(deviceToken).matches();
            case HUAWEI_PLATFORM:
                // TODO: Implement specific validation for Huawei device tokens
                return deviceToken.length() >= 40;
            default:
                // For other platforms, just ensure the token is not empty
                return !deviceToken.trim().isEmpty();
        }
    }

    /**
     * Builds a platform-specific payload for the notification based on the target platform
     * 
     * @return A map containing platform-specific payload fields
     */
    public Map<String, Object> buildPlatformPayload() {
        Map<String, Object> payload = new HashMap<>();
        
        // Add common fields
        payload.put("title", getSubject());
        payload.put("body", getContent());
        
        // Add custom data if available
        if (customData != null && !customData.isEmpty()) {
            payload.put("data", customData);
        }
        
        // Add platform-specific fields
        if (IOS_PLATFORM.equals(platform)) {
            Map<String, Object> apsPayload = new HashMap<>();
            Map<String, Object> alert = new HashMap<>();
            
            alert.put("title", getSubject());
            alert.put("body", getContent());
            
            apsPayload.put("alert", alert);
            
            // Add badge if specified
            if (badge != null) {
                apsPayload.put("badge", badge);
            }
            
            // Add sound if specified
            if (sound != null && !sound.isEmpty()) {
                apsPayload.put("sound", sound);
            }
            
            payload.put("aps", apsPayload);
        } else if (ANDROID_PLATFORM.equals(platform)) {
            // Add Android specific fields
            if (collapseKey != null && !collapseKey.isEmpty()) {
                payload.put("collapse_key", collapseKey);
            }
            
            if (timeToLive != null) {
                payload.put("time_to_live", timeToLive);
            }
            
            // Add sound if specified
            if (sound != null && !sound.isEmpty()) {
                payload.put("sound", sound);
            }
        }
        // FIXME: Add support for other platforms like Huawei
        
        return payload;
    }

    @Override
    public boolean validate() {
        // First, validate the base notification fields
        if (!super.validate()) {
            return false;
        }
        
        // Then validate push notification specific fields
        if (!isValidDeviceToken()) {
            return false;
        }
        
        // Validate badge (iOS-specific)
        if (IOS_PLATFORM.equals(platform) && badge != null && badge < 0) {
            return false;
        }
        
        // Validate TTL
        if (timeToLive != null && timeToLive < 0) {
            return false;
        }
        
        return true;
    }

    /**
     * @return the device token for push notification delivery
     */
    public String getDeviceToken() {
        return deviceToken;
    }

    /**
     * @param deviceToken the device token to set
     */
    public void setDeviceToken(String deviceToken) {
        this.deviceToken = deviceToken;
    }

    /**
     * @return the target platform (iOS, Android, etc.)
     */
    public String getPlatform() {
        return platform;
    }

    /**
     * @param platform the target platform to set
     */
    public void setPlatform(String platform) {
        this.platform = platform;
    }

    /**
     * @return the badge count for iOS notifications
     */
    public Integer getBadge() {
        return badge;
    }

    /**
     * @param badge the badge count to set
     */
    public void setBadge(Integer badge) {
        this.badge = badge;
    }

    /**
     * @return the sound file to play with the notification
     */
    public String getSound() {
        return sound;
    }

    /**
     * @param sound the sound file to set
     */
    public void setSound(String sound) {
        this.sound = sound;
    }

    /**
     * @return the custom data payload for the application
     */
    public Map<String, Object> getCustomData() {
        return customData;
    }

    /**
     * @param customData the custom data payload to set
     */
    public void setCustomData(Map<String, Object> customData) {
        this.customData = customData;
    }

    /**
     * @return the collapse key for Android notifications
     */
    public String getCollapseKey() {
        return collapseKey;
    }

    /**
     * @param collapseKey the collapse key to set
     */
    public void setCollapseKey(String collapseKey) {
        this.collapseKey = collapseKey;
    }

    /**
     * @return the time to live for the notification in seconds
     */
    public Integer getTimeToLive() {
        return timeToLive;
    }

    /**
     * @param timeToLive the time to live to set
     */
    public void setTimeToLive(Integer timeToLive) {
        this.timeToLive = timeToLive;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PushNotificationRequest)) return false;
        if (!super.equals(o)) return false;
        
        PushNotificationRequest that = (PushNotificationRequest) o;
        
        return Objects.equals(deviceToken, that.deviceToken) &&
               Objects.equals(platform, that.platform) &&
               Objects.equals(badge, that.badge) &&
               Objects.equals(sound, that.sound) &&
               Objects.equals(customData, that.customData) &&
               Objects.equals(collapseKey, that.collapseKey) &&
               Objects.equals(timeToLive, that.timeToLive);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            super.hashCode(),
            deviceToken,
            platform,
            badge,
            sound,
            customData,
            collapseKey,
            timeToLive
        );
    }

    @Override
    public String toString() {
        return "PushNotificationRequest{" +
               "deviceToken='" + (deviceToken != null ? "***" : null) + '\'' +
               ", platform='" + platform + '\'' +
               ", badge=" + badge +
               ", sound='" + sound + '\'' +
               ", customData=" + customData +
               ", collapseKey='" + collapseKey + '\'' +
               ", timeToLive=" + timeToLive +
               "} " + super.toString();
    }

    /**
     * Add a custom data field to the notification payload
     * 
     * @param key the key for the custom data field
     * @param value the value for the custom data field
     * @return this PushNotificationRequest instance for method chaining
     */
    public PushNotificationRequest addCustomData(String key, Object value) {
        if (this.customData == null) {
            this.customData = new HashMap<>();
        }
        this.customData.put(key, value);
        return this;
    }
    
    // TODO: Add support for rich push notifications with images and actions
    
    // TODO: Implement platform-specific notification categories for actionable notifications
}