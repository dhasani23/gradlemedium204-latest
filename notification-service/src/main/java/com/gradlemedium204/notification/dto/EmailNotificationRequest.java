package com.gradlemedium204.notification.dto;

import com.gradlemedium204.notification.enums.NotificationChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Specialized data transfer object for email notification requests with email-specific fields.
 * Extends the base NotificationRequest class with additional properties specific to email channel.
 *
 * @author gradlemedium204-notification-service
 * @version 1.0
 */
public class EmailNotificationRequest extends NotificationRequest {

    // Common regex pattern for validating email addresses
    private static final Pattern EMAIL_PATTERN = 
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    
    // Email-specific fields
    private String fromAddress;
    private String replyToAddress;
    private List<String> ccRecipients;
    private List<String> bccRecipients;
    private List<String> attachments;
    private boolean isHtml;
    
    /**
     * Default constructor. Sets the notification channel to EMAIL.
     */
    public EmailNotificationRequest() {
        super();
        this.setChannel(NotificationChannel.EMAIL);
        this.ccRecipients = new ArrayList<>();
        this.bccRecipients = new ArrayList<>();
        this.attachments = new ArrayList<>();
        this.isHtml = false;
    }
    
    /**
     * Checks if the email has attachments.
     * 
     * @return true if there are one or more attachments, false otherwise
     */
    public boolean hasAttachments() {
        return attachments != null && !attachments.isEmpty();
    }
    
    /**
     * Validates all email addresses in the request including recipient, from, reply-to, CC and BCC.
     * 
     * @return true if all email addresses are valid, false otherwise
     */
    public boolean validateEmailAddresses() {
        // Check primary recipient email
        if (getRecipientEmail() == null || !EMAIL_PATTERN.matcher(getRecipientEmail()).matches()) {
            return false;
        }
        
        // Check sender email
        if (fromAddress == null || !EMAIL_PATTERN.matcher(fromAddress).matches()) {
            return false;
        }
        
        // Check reply-to email if present
        if (replyToAddress != null && !replyToAddress.isEmpty() && 
                !EMAIL_PATTERN.matcher(replyToAddress).matches()) {
            return false;
        }
        
        // Check CC recipients
        if (ccRecipients != null) {
            for (String email : ccRecipients) {
                if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
                    return false;
                }
            }
        }
        
        // Check BCC recipients
        if (bccRecipients != null) {
            for (String email : bccRecipients) {
                if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Extended validation method that includes base validation and email-specific validation.
     * 
     * @return true if the request is valid, false otherwise
     */
    @Override
    public boolean validate() {
        // First perform base validation
        if (!super.validate()) {
            return false;
        }
        
        // Ensure channel is set to EMAIL
        if (getChannel() != NotificationChannel.EMAIL) {
            return false;
        }
        
        // From address is required for email
        if (fromAddress == null || fromAddress.trim().isEmpty()) {
            return false;
        }
        
        // Validate all email addresses
        return validateEmailAddresses();
    }

    /**
     * @return sender email address
     */
    public String getFromAddress() {
        return fromAddress;
    }

    /**
     * @param fromAddress sender email address to set
     */
    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }

    /**
     * @return reply-to email address
     */
    public String getReplyToAddress() {
        return replyToAddress;
    }

    /**
     * @param replyToAddress reply-to email address to set
     */
    public void setReplyToAddress(String replyToAddress) {
        this.replyToAddress = replyToAddress;
    }

    /**
     * @return list of carbon copy recipients
     */
    public List<String> getCcRecipients() {
        return ccRecipients;
    }

    /**
     * @param ccRecipients list of carbon copy recipients to set
     */
    public void setCcRecipients(List<String> ccRecipients) {
        this.ccRecipients = ccRecipients;
    }

    /**
     * @return list of blind carbon copy recipients
     */
    public List<String> getBccRecipients() {
        return bccRecipients;
    }

    /**
     * @param bccRecipients list of blind carbon copy recipients to set
     */
    public void setBccRecipients(List<String> bccRecipients) {
        this.bccRecipients = bccRecipients;
    }

    /**
     * @return list of file paths or URLs of email attachments
     */
    public List<String> getAttachments() {
        return attachments;
    }

    /**
     * @param attachments list of file paths or URLs of email attachments to set
     */
    public void setAttachments(List<String> attachments) {
        this.attachments = attachments;
    }

    /**
     * @return true if content is HTML formatted, false otherwise
     */
    public boolean isHtml() {
        return isHtml;
    }

    /**
     * @param isHtml flag indicating if content is HTML formatted
     */
    public void setHtml(boolean isHtml) {
        this.isHtml = isHtml;
    }
    
    /**
     * Add a single attachment to the email.
     * 
     * @param attachment file path or URL to add as attachment
     */
    public void addAttachment(String attachment) {
        if (this.attachments == null) {
            this.attachments = new ArrayList<>();
        }
        this.attachments.add(attachment);
    }
    
    /**
     * Add a single CC recipient.
     * 
     * @param email email address to add to CC list
     */
    public void addCcRecipient(String email) {
        if (this.ccRecipients == null) {
            this.ccRecipients = new ArrayList<>();
        }
        this.ccRecipients.add(email);
    }
    
    /**
     * Add a single BCC recipient.
     * 
     * @param email email address to add to BCC list
     */
    public void addBccRecipient(String email) {
        if (this.bccRecipients == null) {
            this.bccRecipients = new ArrayList<>();
        }
        this.bccRecipients.add(email);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        EmailNotificationRequest that = (EmailNotificationRequest) o;
        
        return isHtml == that.isHtml &&
               Objects.equals(fromAddress, that.fromAddress) &&
               Objects.equals(replyToAddress, that.replyToAddress) &&
               Objects.equals(ccRecipients, that.ccRecipients) &&
               Objects.equals(bccRecipients, that.bccRecipients) &&
               Objects.equals(attachments, that.attachments);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            super.hashCode(), fromAddress, replyToAddress, 
            ccRecipients, bccRecipients, attachments, isHtml
        );
    }

    @Override
    public String toString() {
        return "EmailNotificationRequest{" +
               "fromAddress='" + (fromAddress != null ? "***@***" : null) + '\'' +
               ", replyToAddress='" + (replyToAddress != null ? "***@***" : null) + '\'' +
               ", ccRecipients=" + (ccRecipients != null ? ccRecipients.size() + " recipient(s)" : "null") +
               ", bccRecipients=" + (bccRecipients != null ? bccRecipients.size() + " recipient(s)" : "null") +
               ", attachments=" + (attachments != null ? attachments.size() + " attachment(s)" : "null") +
               ", isHtml=" + isHtml +
               "} " + super.toString();
    }
    
    // TODO: Implement file size validation for attachments
    
    // TODO: Add support for inline attachments with content IDs for HTML emails
    
    // FIXME: Improve email validation to handle internationalized domain names
}