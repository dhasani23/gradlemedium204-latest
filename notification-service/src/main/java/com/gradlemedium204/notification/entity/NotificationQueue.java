package com.gradlemedium204.notification.entity;

import com.gradlemedium204.notification.enums.NotificationPriority;
import com.gradlemedium204.notification.enums.NotificationStatus;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Entity representing queued notifications awaiting processing.
 * This class tracks notifications in the processing queue with priority and scheduling information.
 * It provides mechanisms for managing retry attempts and determining notification expiration status.
 *
 * @author gradlemedium204-notification-service
 * @version 1.0
 */
@Entity
@Table(name = "notification_queue")
public class NotificationQueue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", nullable = false, unique = true)
    private String notificationId;

    @Column(name = "payload", columnDefinition = "TEXT", nullable = false)
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private NotificationPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private NotificationStatus status;

    @Column(name = "scheduled_time", nullable = false)
    private LocalDateTime scheduledTime;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "max_attempts", nullable = false)
    private Integer maxAttempts;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "processed_at")
    private LocalDateTime processedAt;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    /**
     * Default constructor required by JPA
     */
    public NotificationQueue() {
        // Default constructor required by JPA
    }

    /**
     * Creates a notification queue entry with essential fields.
     *
     * @param notificationId Unique identifier for the notification
     * @param payload JSON payload containing notification data
     * @param priority Processing priority level
     * @param scheduledTime Time when the notification should be processed
     */
    public NotificationQueue(String notificationId, String payload, NotificationPriority priority, LocalDateTime scheduledTime) {
        this.notificationId = notificationId;
        this.payload = payload;
        this.priority = priority;
        this.scheduledTime = scheduledTime;
        this.status = NotificationStatus.PENDING;
        this.attemptCount = 0;
        this.maxAttempts = priority.getMaxRetryAttempts();
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Increments the attempt counter for this notification.
     * This method should be called whenever a processing attempt is made.
     */
    public void incrementAttemptCount() {
        this.attemptCount++;
        
        // If we've reached max attempts, update status to reflect final failure
        if (this.attemptCount >= this.maxAttempts && this.status == NotificationStatus.FAILED) {
            // Status already FAILED, no need to update
        } else if (this.attemptCount >= this.maxAttempts) {
            // We've exceeded retry attempts but status might not be FAILED yet
            this.status = NotificationStatus.FAILED;
            this.errorMessage = this.errorMessage != null ? 
                this.errorMessage + " (Max attempts reached)" : 
                "Max retry attempts reached";
        }
    }

    /**
     * Checks if the notification has expired based on scheduled time and current time.
     * A notification is considered expired if it has been in the queue for too long without processing.
     *
     * @return true if the notification has expired, false otherwise
     */
    public boolean isExpired() {
        if (status.isTerminalState()) {
            return false; // Terminal states are never considered expired
        }

        // Calculate expiration threshold based on priority
        int expirationHours;
        switch (priority) {
            case URGENT:
                expirationHours = 1;
                break;
            case HIGH:
                expirationHours = 6;
                break;
            case NORMAL:
                expirationHours = 24;
                break;
            case LOW:
                expirationHours = 72;
                break;
            default:
                expirationHours = 24;
                break;
        }

        LocalDateTime expirationTime = scheduledTime.plusHours(expirationHours);
        return LocalDateTime.now().isAfter(expirationTime);
    }

    /**
     * Determines if the notification can be retried based on current attempt count and max attempts.
     *
     * @return true if the notification can be retried, false if max attempts have been reached or status doesn't allow retries
     */
    public boolean canRetry() {
        if (!status.canRetry()) {
            return false; // Current status doesn't allow retries
        }
        
        return attemptCount < maxAttempts;
    }

    /**
     * Calculates the next attempt time based on priority level and current attempt count.
     * Uses exponential backoff strategy with base delay determined by priority.
     *
     * @return The LocalDateTime when the next retry attempt should be scheduled
     */
    public LocalDateTime calculateNextAttemptTime() {
        if (!canRetry()) {
            throw new IllegalStateException("Cannot calculate next attempt time for a notification that can't be retried");
        }
        
        // Base delay from priority
        int baseDelayMinutes = priority.getBaseRetryDelayMinutes();
        
        // Apply exponential backoff based on attempt count (2^attempt * baseDelay)
        double exponentialFactor = Math.pow(2, attemptCount);
        long delayMinutes = Math.min(
            (long)(baseDelayMinutes * exponentialFactor),
            24 * 60 // Cap at 24 hours
        );
        
        return LocalDateTime.now().plus(delayMinutes, ChronoUnit.MINUTES);
    }

    /**
     * Marks this notification as failed with the provided error message.
     *
     * @param errorMessage The error message describing the failure reason
     */
    public void markAsFailed(String errorMessage) {
        this.status = NotificationStatus.FAILED;
        this.errorMessage = errorMessage;
        this.processedAt = LocalDateTime.now();
    }

    /**
     * Marks this notification as delivered/processed successfully.
     */
    public void markAsDelivered() {
        this.status = NotificationStatus.DELIVERED;
        this.processedAt = LocalDateTime.now();
    }

    /**
     * Marks this notification as processing.
     */
    public void markAsProcessing() {
        this.status = NotificationStatus.PROCESSING;
    }

    // Standard getters and setters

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

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public NotificationPriority getPriority() {
        return priority;
    }

    public void setPriority(NotificationPriority priority) {
        this.priority = priority;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public Integer getAttemptCount() {
        return attemptCount;
    }

    public void setAttemptCount(Integer attemptCount) {
        this.attemptCount = attemptCount;
    }

    public Integer getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(Integer maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "NotificationQueue{" +
                "id=" + id +
                ", notificationId='" + notificationId + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                ", scheduledTime=" + scheduledTime +
                ", attemptCount=" + attemptCount +
                ", maxAttempts=" + maxAttempts +
                '}';
    }
    
    // TODO: Add metrics tracking for queue statistics
    
    // FIXME: Consider adding validation for payload size limits
}