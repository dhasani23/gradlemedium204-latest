package com.gradlemedium204.notification.entity;

import com.gradlemedium204.notification.enums.RetryStatus;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Entity representing failed notification attempts with retry count, next attempt time, 
 * and failure reasons. This class keeps track of notification retry attempts and manages
 * exponential backoff strategy for repeated delivery attempts.
 */
@Entity
@Table(name = "notification_retry")
public class NotificationRetry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "notification_id", nullable = false)
    private String notificationId;

    @Column(name = "original_payload", columnDefinition = "TEXT")
    private String originalPayload;

    @Column(name = "retry_count")
    private Integer retryCount = 0;

    @Column(name = "max_retries")
    private Integer maxRetries;

    @Enumerated(EnumType.STRING)
    @Column(name = "retry_status")
    private RetryStatus retryStatus;

    @Column(name = "next_attempt_time")
    private LocalDateTime nextAttemptTime;

    @Column(name = "backoff_multiplier")
    private Double backoffMultiplier;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_attempt_at")
    private LocalDateTime lastAttemptAt;

    /**
     * Default constructor required by JPA
     */
    public NotificationRetry() {
        this.createdAt = LocalDateTime.now();
        this.retryCount = 0;
        this.retryStatus = RetryStatus.SCHEDULED;
    }

    /**
     * Constructor with required fields
     *
     * @param notificationId     ID of the notification being retried
     * @param originalPayload    Original notification payload for retry
     * @param maxRetries         Maximum number of retry attempts allowed
     * @param backoffMultiplier  Multiplier for exponential backoff calculation
     */
    public NotificationRetry(String notificationId, String originalPayload, Integer maxRetries, Double backoffMultiplier) {
        this();
        this.notificationId = notificationId;
        this.originalPayload = originalPayload;
        this.maxRetries = maxRetries;
        this.backoffMultiplier = backoffMultiplier;
        this.nextAttemptTime = calculateNextAttemptTime();
    }

    /**
     * Calculate the next retry attempt time using exponential backoff algorithm.
     * The formula is: baseDelay * (backoffMultiplier ^ retryCount)
     * This creates increasingly longer delays between retry attempts.
     *
     * @return LocalDateTime when the next retry attempt should be made
     */
    public LocalDateTime calculateNextAttemptTime() {
        if (retryCount == null || retryCount < 0) {
            retryCount = 0;
        }
        
        // Base delay in minutes (starting with 1 minute)
        int baseDelayMinutes = 1;
        
        // Calculate delay with exponential backoff
        double delayMinutes = baseDelayMinutes * Math.pow(backoffMultiplier, retryCount);
        
        // Cap the maximum delay at 24 hours
        delayMinutes = Math.min(delayMinutes, 24 * 60);
        
        // Convert to seconds to get more precision in the scheduling
        long delaySeconds = Math.round(delayMinutes * 60);
        
        // Calculate next attempt time
        return LocalDateTime.now().plus(delaySeconds, ChronoUnit.SECONDS);
    }

    /**
     * Increment the retry count and update the next attempt time.
     * This method should be called when scheduling a new retry attempt.
     */
    public void incrementRetryCount() {
        this.retryCount++;
        this.lastAttemptAt = LocalDateTime.now();
        
        // If we've reached max retries, set status to EXHAUSTED
        if (isRetryExhausted()) {
            this.retryStatus = RetryStatus.EXHAUSTED;
        } else {
            // Otherwise, schedule the next attempt
            this.nextAttemptTime = calculateNextAttemptTime();
            this.retryStatus = RetryStatus.SCHEDULED;
        }
    }

    /**
     * Check if maximum retry attempts have been reached.
     *
     * @return true if retry attempts are exhausted, false otherwise
     */
    public boolean isRetryExhausted() {
        return this.retryCount >= this.maxRetries;
    }
    
    /**
     * Record a failure with error message and update status
     *
     * @param errorMessage Error message describing the failure
     */
    public void recordFailure(String errorMessage) {
        this.lastError = errorMessage;
        this.retryStatus = RetryStatus.FAILED;
        this.lastAttemptAt = LocalDateTime.now();
    }
    
    /**
     * Mark this retry as successful
     */
    public void markSuccessful() {
        this.retryStatus = RetryStatus.SUCCEEDED;
        this.lastAttemptAt = LocalDateTime.now();
    }

    /**
     * Mark this retry as in progress
     */
    public void markInProgress() {
        this.retryStatus = RetryStatus.IN_PROGRESS;
    }
    
    /**
     * Cancel this retry attempt
     */
    public void cancel() {
        this.retryStatus = RetryStatus.CANCELLED;
    }
    
    /**
     * Check if this retry is currently scheduled for future execution
     * 
     * @return true if the retry is scheduled, false otherwise
     */
    public boolean isScheduled() {
        return RetryStatus.SCHEDULED.equals(this.retryStatus);
    }
    
    /**
     * Check if this retry is ready to be executed based on next attempt time
     * 
     * @return true if the next attempt time has passed, false otherwise
     */
    public boolean isReadyForExecution() {
        return isScheduled() && LocalDateTime.now().isAfter(this.nextAttemptTime);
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

    public String getOriginalPayload() {
        return originalPayload;
    }

    public void setOriginalPayload(String originalPayload) {
        this.originalPayload = originalPayload;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(Integer retryCount) {
        this.retryCount = retryCount;
    }

    public Integer getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(Integer maxRetries) {
        this.maxRetries = maxRetries;
    }

    public RetryStatus getRetryStatus() {
        return retryStatus;
    }

    public void setRetryStatus(RetryStatus retryStatus) {
        this.retryStatus = retryStatus;
    }

    public LocalDateTime getNextAttemptTime() {
        return nextAttemptTime;
    }

    public void setNextAttemptTime(LocalDateTime nextAttemptTime) {
        this.nextAttemptTime = nextAttemptTime;
    }

    public Double getBackoffMultiplier() {
        return backoffMultiplier;
    }

    public void setBackoffMultiplier(Double backoffMultiplier) {
        this.backoffMultiplier = backoffMultiplier;
    }

    public String getLastError() {
        return lastError;
    }

    public void setLastError(String lastError) {
        this.lastError = lastError;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastAttemptAt() {
        return lastAttemptAt;
    }

    public void setLastAttemptAt(LocalDateTime lastAttemptAt) {
        this.lastAttemptAt = lastAttemptAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationRetry that = (NotificationRetry) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(notificationId, that.notificationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, notificationId);
    }

    @Override
    public String toString() {
        return "NotificationRetry{" +
                "id=" + id +
                ", notificationId='" + notificationId + '\'' +
                ", retryCount=" + retryCount +
                ", maxRetries=" + maxRetries +
                ", retryStatus=" + retryStatus +
                ", nextAttemptTime=" + nextAttemptTime +
                '}';
    }
    
    // TODO: Add monitoring hooks to track retry metrics
    
    // FIXME: Consider adding circuit breaker pattern for systematic failures
}