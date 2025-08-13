package com.gradlemedium204.notification.enums;

/**
 * Enumeration defining different types of notifications for categorization and preference management.
 * Each notification type defines its default delivery channel and whether users can opt out of it.
 * 
 * This enum is used throughout the notification service to categorize notifications and manage
 * user preferences for different notification categories.
 */
public enum NotificationType {

    /**
     * Welcome notifications for new users.
     * These are typically sent when a user first registers for the service.
     */
    WELCOME(NotificationChannel.EMAIL, false),
    
    /**
     * Order confirmation notifications.
     * Sent when a user places an order to confirm the details and provide order tracking information.
     */
    ORDER_CONFIRMATION(NotificationChannel.EMAIL, false),
    
    /**
     * Shipping and delivery status updates.
     * These notifications inform users about the progress of their order's delivery.
     */
    SHIPPING_UPDATE(NotificationChannel.EMAIL, true),
    
    /**
     * Payment due and reminder notifications.
     * These are sent to remind users about upcoming or overdue payments.
     */
    PAYMENT_REMINDER(NotificationChannel.EMAIL, false),
    
    /**
     * Marketing and promotional notifications.
     * These include special offers, discounts, and other marketing communications.
     */
    PROMOTIONAL(NotificationChannel.EMAIL, true),
    
    /**
     * Security and account safety alerts.
     * These include notifications about password changes, unusual account activity, etc.
     */
    SECURITY_ALERT(NotificationChannel.EMAIL, false);

    private final NotificationChannel defaultChannel;
    private final boolean optional;

    /**
     * Constructor for NotificationType enum.
     * 
     * @param defaultChannel The default channel to use for this notification type
     * @param optional Whether users can opt out of receiving this type of notification
     */
    NotificationType(NotificationChannel defaultChannel, boolean optional) {
        this.defaultChannel = defaultChannel;
        this.optional = optional;
    }

    /**
     * Get the default delivery channel for this notification type.
     * This channel will be used if no specific channel is specified in the notification request.
     * 
     * @return The default NotificationChannel for this notification type
     */
    public NotificationChannel getDefaultChannel() {
        return defaultChannel;
    }

    /**
     * Check if users can opt out of this notification type.
     * Some notification types (like security alerts) may be mandatory, while others
     * (like promotional notifications) can be opted out of by users.
     * 
     * @return true if users can opt out of this notification type, false otherwise
     */
    public boolean isOptional() {
        return optional;
    }
    
    // TODO: Add method to get appropriate notification template ID based on type and channel
    
    // FIXME: Some notification types may need different default channels for mobile users
}