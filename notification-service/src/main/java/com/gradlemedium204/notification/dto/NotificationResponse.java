package com.gradlemedium204.notification.dto;

import com.gradlemedium204.notification.enums.NotificationStatus;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data transfer object for notification operation responses including status,
 * tracking information, and error details. This class provides information 
 * about the result of notification processing operations.
 * 
 * @since 1.0
 */
public class NotificationResponse {
    
    /**
     * Unique identifier of the processed notification
     */
    private String notificationId;
    
    /**
     * Current status of the notification
     */
    private NotificationStatus status;
    
    /**
     * Status message or description
     */
    private String message;
    
    /**
     * External tracking identifier from delivery service
     */
    private String trackingId;
    
    /**
     * Timestamp of the response generation
     */
    private LocalDateTime timestamp;
    
    /**
     * Error code if the notification failed
     */
    private String errorCode;
    
    /**
     * Detailed error message if the notification failed
     */
    private String errorMessage;
    
    /**
     * Default constructor
     */
    public NotificationResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Constructs a response with the essential fields
     * 
     * @param notificationId The notification identifier
     * @param status The status of the notification
     * @param message The status message
     */
    public NotificationResponse(String notificationId, NotificationStatus status, String message) {
        this.notificationId = notificationId;
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Factory method to create a successful response
     * 
     * @param notificationId The notification identifier
     * @param message The success message
     * @param trackingId Optional tracking ID from the delivery service
     * @return A new NotificationResponse instance with success status
     */
    public static NotificationResponse createSuccessResponse(String notificationId, String message, String trackingId) {
        NotificationResponse response = new NotificationResponse(notificationId, NotificationStatus.SENT, message);
        response.setTrackingId(trackingId);
        return response;
    }
    
    /**
     * Factory method to create a delivered response
     * 
     * @param notificationId The notification identifier
     * @param trackingId The tracking ID from the delivery service
     * @return A new NotificationResponse instance with delivered status
     */
    public static NotificationResponse createDeliveredResponse(String notificationId, String trackingId) {
        NotificationResponse response = new NotificationResponse(
            notificationId, 
            NotificationStatus.DELIVERED,
            "Notification successfully delivered"
        );
        response.setTrackingId(trackingId);
        return response;
    }
    
    /**
     * Factory method to create an error response
     * 
     * @param notificationId The notification identifier
     * @param errorMessage The error message
     * @param errorCode The error code
     * @return A new NotificationResponse instance with failed status
     */
    public static NotificationResponse createErrorResponse(String notificationId, String errorMessage, String errorCode) {
        NotificationResponse response = new NotificationResponse(
            notificationId, 
            NotificationStatus.FAILED,
            "Notification delivery failed"
        );
        response.setErrorCode(errorCode);
        response.setErrorMessage(errorMessage);
        return response;
    }
    
    /**
     * Check if the notification operation was successful
     * 
     * @return true if the status indicates success (SENT or DELIVERED), false otherwise
     */
    public boolean isSuccess() {
        return status == NotificationStatus.SENT || status == NotificationStatus.DELIVERED;
    }
    
    /**
     * Check if the response contains error information
     * 
     * @return true if error information is present, false otherwise
     */
    public boolean hasError() {
        return status == NotificationStatus.FAILED || errorCode != null || errorMessage != null;
    }
    
    // Getters and Setters
    
    public String getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }
    
    public NotificationStatus getStatus() {
        return status;
    }
    
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getTrackingId() {
        return trackingId;
    }
    
    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationResponse that = (NotificationResponse) o;
        return Objects.equals(notificationId, that.notificationId) &&
               status == that.status &&
               Objects.equals(message, that.message) &&
               Objects.equals(trackingId, that.trackingId) &&
               Objects.equals(timestamp, that.timestamp) &&
               Objects.equals(errorCode, that.errorCode) &&
               Objects.equals(errorMessage, that.errorMessage);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(notificationId, status, message, trackingId, timestamp, errorCode, errorMessage);
    }
    
    @Override
    public String toString() {
        return "NotificationResponse{" +
               "notificationId='" + notificationId + '\'' +
               ", status=" + status +
               ", message='" + message + '\'' +
               ", trackingId='" + trackingId + '\'' +
               ", timestamp=" + timestamp +
               ", errorCode='" + errorCode + '\'' +
               ", errorMessage='" + errorMessage + '\'' +
               '}';
    }
    
    // TODO: Add support for attaching delivery metrics to successful responses
    
    // FIXME: Consider normalizing error codes across different notification channels
}