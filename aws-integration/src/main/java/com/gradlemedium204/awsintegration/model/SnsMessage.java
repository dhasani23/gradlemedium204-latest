package com.gradlemedium204.awsintegration.model;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Data model representing an SNS message with metadata.
 * This class encapsulates the structure and content of messages published to AWS SNS topics,
 * including the message content, topic information, and associated metadata.
 */
public class SnsMessage {

    private String messageId;
    private String topicArn;
    private String subject;
    private String message;
    private LocalDateTime timestamp;
    private Map<String, Object> messageAttributes;

    /**
     * Default constructor.
     * Initializes a new SNS message with default values and a generated message ID.
     */
    public SnsMessage() {
        this.messageId = generateMessageId();
        this.timestamp = LocalDateTime.now();
        this.messageAttributes = new HashMap<>();
    }

    /**
     * Constructor with topic ARN, subject and message.
     * 
     * @param topicArn The ARN of the SNS topic
     * @param subject The subject of the message
     * @param message The content of the message
     */
    public SnsMessage(String topicArn, String subject, String message) {
        this();
        this.topicArn = topicArn;
        this.subject = subject;
        this.message = message;
    }

    /**
     * Generates a unique message ID for this SNS message.
     * 
     * @return A unique string ID
     */
    private String generateMessageId() {
        // FIXME: Consider using a more sophisticated ID generation mechanism
        return UUID.randomUUID().toString();
    }

    /**
     * Get the unique message identifier.
     * 
     * @return The message ID
     */
    public String getMessageId() {
        return messageId;
    }

    /**
     * Set the message identifier.
     * 
     * @param messageId The message ID to set
     */
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    /**
     * Get the ARN of the SNS topic.
     * 
     * @return The topic ARN
     */
    public String getTopicArn() {
        return topicArn;
    }

    /**
     * Set the ARN of the SNS topic.
     * 
     * @param topicArn The topic ARN to set
     */
    public void setTopicArn(String topicArn) {
        this.topicArn = topicArn;
    }

    /**
     * Get the subject of the message.
     * 
     * @return The message subject
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Set the subject of the message.
     * 
     * @param subject The subject to set
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * Get the content of the message.
     * 
     * @return The message content
     */
    public String getMessage() {
        return message;
    }

    /**
     * Set the content of the message.
     * 
     * @param message The message content to set
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Get the timestamp when the message was created.
     * 
     * @return The message timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Set the timestamp for the message.
     * 
     * @param timestamp The timestamp to set
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Get the message attributes.
     * Returns an unmodifiable view of the attributes to prevent direct modifications.
     * 
     * @return An unmodifiable map of message attributes
     */
    public Map<String, Object> getMessageAttributes() {
        return Collections.unmodifiableMap(messageAttributes);
    }

    /**
     * Set the message attributes.
     * 
     * @param messageAttributes The message attributes to set
     */
    public void setMessageAttributes(Map<String, Object> messageAttributes) {
        if (messageAttributes == null) {
            this.messageAttributes = new HashMap<>();
        } else {
            this.messageAttributes = new HashMap<>(messageAttributes);
        }
    }

    /**
     * Add a single attribute to the message attributes map.
     * 
     * @param key The attribute key
     * @param value The attribute value
     */
    public void addAttribute(String key, Object value) {
        if (key != null) {
            this.messageAttributes.put(key, value);
        }
    }

    /**
     * Remove an attribute from the message attributes map.
     * 
     * @param key The key of the attribute to remove
     * @return The value that was removed, or null if the key wasn't present
     */
    public Object removeAttribute(String key) {
        return this.messageAttributes.remove(key);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        SnsMessage that = (SnsMessage) o;
        
        if (!Objects.equals(messageId, that.messageId)) return false;
        if (!Objects.equals(topicArn, that.topicArn)) return false;
        if (!Objects.equals(subject, that.subject)) return false;
        if (!Objects.equals(message, that.message)) return false;
        if (!Objects.equals(timestamp, that.timestamp)) return false;
        return Objects.equals(messageAttributes, that.messageAttributes);
    }

    @Override
    public int hashCode() {
        int result = messageId != null ? messageId.hashCode() : 0;
        result = 31 * result + (topicArn != null ? topicArn.hashCode() : 0);
        result = 31 * result + (subject != null ? subject.hashCode() : 0);
        result = 31 * result + (message != null ? message.hashCode() : 0);
        result = 31 * result + (timestamp != null ? timestamp.hashCode() : 0);
        result = 31 * result + (messageAttributes != null ? messageAttributes.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "SnsMessage{" +
                "messageId='" + messageId + '\'' +
                ", topicArn='" + topicArn + '\'' +
                ", subject='" + subject + '\'' +
                // Not including actual message content in toString for security/readability
                ", message='" + (message != null ? "[content]" : "null") + '\'' +
                ", timestamp=" + timestamp +
                ", messageAttributesCount=" + (messageAttributes != null ? messageAttributes.size() : 0) +
                '}';
    }

    /**
     * Creates a builder for fluent SnsMessage construction.
     * 
     * @return A new SnsMessageBuilder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder class for creating SnsMessage instances in a fluent way.
     */
    public static class Builder {
        private final SnsMessage message;

        private Builder() {
            message = new SnsMessage();
        }

        public Builder withTopicArn(String topicArn) {
            message.setTopicArn(topicArn);
            return this;
        }

        public Builder withSubject(String subject) {
            message.setSubject(subject);
            return this;
        }

        public Builder withMessage(String content) {
            message.setMessage(content);
            return this;
        }

        public Builder withMessageId(String messageId) {
            message.setMessageId(messageId);
            return this;
        }

        public Builder withTimestamp(LocalDateTime timestamp) {
            message.setTimestamp(timestamp);
            return this;
        }

        public Builder withAttribute(String key, Object value) {
            message.addAttribute(key, value);
            return this;
        }

        public Builder withAttributes(Map<String, Object> attributes) {
            message.setMessageAttributes(attributes);
            return this;
        }

        public SnsMessage build() {
            // TODO: Add validation logic here before returning the built message
            return message;
        }
    }
}