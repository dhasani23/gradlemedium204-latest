package com.gradlemedium204.notification.dto;

import com.gradlemedium204.notification.enums.NotificationChannel;
import com.gradlemedium204.notification.enums.NotificationPriority;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Data transfer object for incoming notification requests containing recipient,
 * content, and delivery preferences. This class provides a standardized format
 * for sending notifications across different channels within the application.
 *
 * @author gradlemedium204-notification-service
 * @version 1.0
 */
public class NotificationRequest {

    // Common regex pattern for validating email addresses
    private static final Pattern EMAIL_PATTERN = 
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    
    // Common regex pattern for validating phone numbers (simplified)
    private static final Pattern PHONE_PATTERN = 
            Pattern.compile("^\\+?[0-9]{10,15}$");
    
    // Recipient information
    private String recipientId;
    private String recipientEmail;
    private String recipientPhone;
    
    // Notification content
    private String subject;
    private String content;
    
    // Template information
    private String templateId;
    private Map<String, Object> templateVariables;
    
    // Delivery preferences
    private NotificationChannel channel;
    private NotificationPriority priority;
    private LocalDateTime scheduledTime;
    
    /**
     * Default constructor
     */
    public NotificationRequest() {
        // Default priority is NORMAL if not specified
        this.priority = NotificationPriority.NORMAL;
        
        // By default, notification is scheduled for immediate delivery
        this.scheduledTime = LocalDateTime.now();
    }
    
    /**
     * Validates the notification request for required fields and constraints.
     * Ensures that all necessary data is provided based on the selected channel.
     *
     * @return true if the request is valid, false otherwise
     */
    public boolean validate() {
        // Recipient ID is always required
        if (recipientId == null || recipientId.trim().isEmpty()) {
            return false;
        }
        
        // Channel-specific validations
        if (channel == NotificationChannel.EMAIL) {
            if (recipientEmail == null || !EMAIL_PATTERN.matcher(recipientEmail).matches()) {
                return false;
            }
        } else if (channel == NotificationChannel.SMS) {
            if (recipientPhone == null || !PHONE_PATTERN.matcher(recipientPhone).matches()) {
                return false;
            }
        } else if (channel == null) {
            // Channel must be specified
            return false;
        }
        
        // Validate content requirements
        if (hasTemplate()) {
            // If using template, templateId must be provided
            if (templateId == null || templateId.trim().isEmpty()) {
                return false;
            }
            // Template variables are optional
        } else {
            // If not using template, content must be provided directly
            if ((content == null || content.trim().isEmpty()) && 
                (subject == null || subject.trim().isEmpty())) {
                return false;
            }
        }
        
        // Scheduled time cannot be in the past
        if (scheduledTime != null && scheduledTime.isBefore(LocalDateTime.now())) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Checks if the request uses a template for content generation.
     *
     * @return true if the request specifies a template ID, false otherwise
     */
    public boolean hasTemplate() {
        return templateId != null && !templateId.trim().isEmpty();
    }

    /**
     * @return the unique identifier of the notification recipient
     */
    public String getRecipientId() {
        return recipientId;
    }

    /**
     * @param recipientId the unique identifier of the notification recipient to set
     */
    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    /**
     * @return the email address of the recipient
     */
    public String getRecipientEmail() {
        return recipientEmail;
    }

    /**
     * @param recipientEmail the email address of the recipient to set
     */
    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    /**
     * @return the phone number of the recipient for SMS notifications
     */
    public String getRecipientPhone() {
        return recipientPhone;
    }

    /**
     * @param recipientPhone the phone number of the recipient for SMS notifications to set
     */
    public void setRecipientPhone(String recipientPhone) {
        this.recipientPhone = recipientPhone;
    }

    /**
     * @return the subject line or title of the notification
     */
    public String getSubject() {
        return subject;
    }

    /**
     * @param subject the subject line or title of the notification to set
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * @return the main content body of the notification
     */
    public String getContent() {
        return content;
    }

    /**
     * @param content the main content body of the notification to set
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * @return the template identifier for formatted notifications
     */
    public String getTemplateId() {
        return templateId;
    }

    /**
     * @param templateId the template identifier for formatted notifications to set
     */
    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    /**
     * @return the variables to be substituted in the template
     */
    public Map<String, Object> getTemplateVariables() {
        return templateVariables;
    }

    /**
     * @param templateVariables the variables to be substituted in the template to set
     */
    public void setTemplateVariables(Map<String, Object> templateVariables) {
        this.templateVariables = templateVariables;
    }

    /**
     * @return the preferred delivery channel for the notification
     */
    public NotificationChannel getChannel() {
        return channel;
    }

    /**
     * @param channel the preferred delivery channel for the notification to set
     */
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }

    /**
     * @return the priority level of the notification
     */
    public NotificationPriority getPriority() {
        return priority;
    }

    /**
     * @param priority the priority level of the notification to set
     */
    public void setPriority(NotificationPriority priority) {
        this.priority = priority;
    }

    /**
     * @return the scheduled delivery time for the notification
     */
    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    /**
     * @param scheduledTime the scheduled delivery time for the notification to set
     */
    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        NotificationRequest that = (NotificationRequest) o;
        
        return Objects.equals(recipientId, that.recipientId) &&
               Objects.equals(recipientEmail, that.recipientEmail) &&
               Objects.equals(recipientPhone, that.recipientPhone) &&
               Objects.equals(subject, that.subject) &&
               Objects.equals(content, that.content) &&
               Objects.equals(templateId, that.templateId) &&
               Objects.equals(templateVariables, that.templateVariables) &&
               channel == that.channel &&
               priority == that.priority &&
               Objects.equals(scheduledTime, that.scheduledTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            recipientId, recipientEmail, recipientPhone,
            subject, content, templateId, templateVariables,
            channel, priority, scheduledTime
        );
    }

    @Override
    public String toString() {
        return "NotificationRequest{" +
               "recipientId='" + recipientId + '\'' +
               ", recipientEmail='" + (recipientEmail != null ? "***@***" : null) + '\'' +
               ", recipientPhone='" + (recipientPhone != null ? "***" : null) + '\'' +
               ", subject='" + subject + '\'' +
               ", content='" + (content != null ? content.substring(0, Math.min(content.length(), 20)) + "..." : null) + '\'' +
               ", templateId='" + templateId + '\'' +
               ", channel=" + channel +
               ", priority=" + priority +
               ", scheduledTime=" + scheduledTime +
               '}';
    }
    
    // TODO: Add builder pattern for more fluent API usage
    
    // TODO: Consider adding validation annotations for Spring validation
    
    // FIXME: Implement more sophisticated validation for international phone numbers
}