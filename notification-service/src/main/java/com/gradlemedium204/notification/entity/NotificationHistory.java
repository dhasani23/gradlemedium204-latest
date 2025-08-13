package com.gradlemedium204.notification.entity;

import com.gradlemedium204.notification.enums.NotificationChannel;
import com.gradlemedium204.notification.enums.NotificationStatus;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing the history of sent notifications including delivery status, 
 * timestamps, and recipient information. This class provides a complete audit trail
 * of all notifications sent through the system.
 * 
 * @since 1.0
 */
@Entity
@Table(name = "notification_history")
public class NotificationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", nullable = false, unique = true)
    private String notificationId;

    @Column(name = "recipient_id", nullable = false)
    private String recipientId;

    @Column(name = "recipient_address", nullable = false)
    private String recipientAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private NotificationStatus status;

    @Column(name = "subject")
    private String subject;

    @Column(name = "content", nullable = false, length = 4000)
    private String content;

    @Column(name = "template_id")
    private String templateId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "tracking_id")
    private String trackingId;

    /**
     * Default constructor for JPA
     */
    public NotificationHistory() {
        this.createdAt = LocalDateTime.now();
        this.status = NotificationStatus.PENDING;
    }

    /**
     * Constructor with essential fields
     * 
     * @param notificationId Unique identifier for the notification
     * @param recipientId Identifier of the notification recipient
     * @param recipientAddress Address used for delivery (email, phone number, etc)
     * @param channel Channel used for notification delivery
     * @param subject Subject or title of the notification
     * @param content Content body of the notification
     */
    public NotificationHistory(String notificationId, String recipientId, String recipientAddress,
                             NotificationChannel channel, String subject, String content) {
        this();
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.recipientAddress = recipientAddress;
        this.channel = channel;
        this.subject = subject;
        this.content = content;
    }

    /**
     * Mark the notification as sent and update the sent timestamp
     */
    public void markAsSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = LocalDateTime.now();
    }

    /**
     * Mark the notification as delivered and update the delivery timestamp
     */
    public void markAsDelivered() {
        this.status = NotificationStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
    }

    /**
     * Mark the notification as failed with an error message
     * 
     * @param errorMessage The error message describing the delivery failure
     */
    public void markAsFailed(String errorMessage) {
        this.status = NotificationStatus.FAILED;
        this.errorMessage = errorMessage;
    }

    /**
     * Checks if the notification has been delivered successfully
     * 
     * @return true if notification status is DELIVERED, false otherwise
     */
    public boolean isDelivered() {
        return NotificationStatus.DELIVERED.equals(this.status);
    }

    /**
     * Checks if the notification is in a failed state
     * 
     * @return true if notification status is FAILED, false otherwise
     */
    public boolean isFailed() {
        return NotificationStatus.FAILED.equals(this.status);
    }

    /**
     * Calculates the delivery time (from sent to delivered) if available
     * 
     * @return Delivery time in milliseconds or null if not applicable
     */
    public Long getDeliveryTimeMillis() {
        if (sentAt != null && deliveredAt != null) {
            return java.time.Duration.between(sentAt, deliveredAt).toMillis();
        }
        return null;
    }

    /**
     * Updates the notification status and sets appropriate timestamps
     * 
     * @param status The new notification status
     * @return The updated NotificationHistory instance
     */
    public NotificationHistory updateStatus(NotificationStatus status) {
        this.status = status;
        
        // Update timestamps based on status
        LocalDateTime now = LocalDateTime.now();
        switch (status) {
            case SENT:
                this.sentAt = now;
                break;
            case DELIVERED:
                this.deliveredAt = now;
                break;
            // Other status cases don't update timestamps
        }
        
        return this;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public String getRecipientAddress() {
        return recipientAddress;
    }

    public void setRecipientAddress(String recipientAddress) {
        this.recipientAddress = recipientAddress;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public LocalDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationHistory that = (NotificationHistory) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(notificationId, that.notificationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, notificationId);
    }

    @Override
    public String toString() {
        return "NotificationHistory{" +
                "id=" + id +
                ", notificationId='" + notificationId + '\'' +
                ", recipientId='" + recipientId + '\'' +
                ", channel=" + channel +
                ", status=" + status +
                ", subject='" + subject + '\'' +
                ", createdAt=" + createdAt +
                ", deliveredAt=" + deliveredAt +
                '}';
    }
    
    // TODO: Add analytics methods to track notification performance metrics
    
    // FIXME: Consider using a more efficient storage solution for notification content
    // as the content can become quite large for certain types of notifications
}