package com.gradlemedium204.notification.service;

import com.gradlemedium204.notification.dto.NotificationRequest;
import com.gradlemedium204.notification.dto.NotificationResponse;

/**
 * Interface defining common operations for all notification channel services.
 * This interface serves as a contract for different notification channel implementations
 * like email, SMS, push notifications, etc. Each implementation will provide channel-specific
 * functionality while adhering to a common interface.
 *
 * @author gradlemedium204-notification-service
 * @version 1.0
 */
public interface NotificationChannelService {

    /**
     * Sends a notification through the specific channel implemented by the service.
     * This is the core method that all notification channels must implement to deliver
     * messages through their respective medium.
     *
     * @param request The notification request containing recipient details, content,
     *               and delivery preferences
     * @return NotificationResponse containing the status of the notification delivery,
     *         tracking information, and any error details if applicable
     * @throws IllegalArgumentException if the request is invalid or incompatible with the channel
     */
    NotificationResponse sendNotification(NotificationRequest request);
    
    /**
     * Validates whether a given notification request can be processed by this channel.
     * Implementations should check for required fields and data formats specific to their channel.
     *
     * @param request The notification request to validate
     * @return true if the request is valid for this channel, false otherwise
     */
    default boolean validateRequest(NotificationRequest request) {
        // Default implementation performs basic validation
        return request != null && request.validate();
    }
    
    /**
     * Returns the maximum payload size supported by this notification channel in bytes.
     * This helps clients determine if their content needs to be truncated or split.
     *
     * @return maximum supported payload size in bytes
     */
    default int getMaxPayloadSize() {
        // Default to a conservative value
        return 4096; // 4KB
    }
    
    /**
     * Checks if this notification channel is currently available and operational.
     * Implementations should perform connectivity checks or service status verification.
     *
     * @return true if the channel is available, false otherwise
     */
    default boolean isChannelAvailable() {
        // Default implementation assumes channel is available
        return true;
    }
    
    /**
     * Returns an estimated delivery time for notifications sent through this channel.
     * This provides clients with an expectation of when the notification might be delivered.
     *
     * @return estimated delivery time in seconds
     */
    default int getEstimatedDeliveryTime() {
        // Default implementation assumes immediate delivery
        return 0;
    }
    
    // TODO: Add methods for batch notification processing to improve performance
    
    // TODO: Add methods for delivery confirmation and notification tracking
    
    // FIXME: Consider adding rate limiting mechanisms to prevent abuse
}