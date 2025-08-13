package com.gradlemedium204.awsintegration.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Data model representing an SQS message with attributes and content.
 * This class encapsulates all the necessary information for processing
 * Amazon SQS messages within the application.
 */
public class SqsMessage {

    // Core message identifiers
    private String messageId;
    private String receiptHandle;
    
    // Message content
    private String body;
    
    // Queue information
    private String queueUrl;
    
    // Message metadata
    private Map<String, String> attributes;
    private Map<String, Object> messageAttributes;

    /**
     * Default constructor.
     * Initializes empty maps for attributes.
     */
    public SqsMessage() {
        this.attributes = new HashMap<>();
        this.messageAttributes = new HashMap<>();
    }

    /**
     * Constructor with message body and queue URL.
     *
     * @param body     The content of the SQS message
     * @param queueUrl The URL of the SQS queue
     */
    public SqsMessage(String body, String queueUrl) {
        this();
        this.body = body;
        this.queueUrl = queueUrl;
    }

    /**
     * Get the unique identifier for this message.
     *
     * @return The message ID
     */
    public String getMessageId() {
        return messageId;
    }

    /**
     * Set the unique identifier for this message.
     *
     * @param messageId The message ID to set
     */
    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    /**
     * Get the receipt handle for message processing.
     * This handle is required when deleting the message from the queue.
     *
     * @return The receipt handle
     */
    public String getReceiptHandle() {
        return receiptHandle;
    }

    /**
     * Set the receipt handle for message processing.
     *
     * @param receiptHandle The receipt handle to set
     */
    public void setReceiptHandle(String receiptHandle) {
        this.receiptHandle = receiptHandle;
    }

    /**
     * Get the message body content.
     *
     * @return The message body
     */
    public String getBody() {
        return body;
    }

    /**
     * Set the message body content.
     *
     * @param body The message body to set
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Get the URL of the SQS queue.
     *
     * @return The queue URL
     */
    public String getQueueUrl() {
        return queueUrl;
    }

    /**
     * Set the URL of the SQS queue.
     *
     * @param queueUrl The queue URL to set
     */
    public void setQueueUrl(String queueUrl) {
        this.queueUrl = queueUrl;
    }

    /**
     * Get the message attributes.
     * Returns an unmodifiable view of the attributes to prevent external modification.
     *
     * @return Unmodifiable map of message attributes
     */
    public Map<String, String> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * Set the message attributes.
     *
     * @param attributes The attributes map to set
     */
    public void setAttributes(Map<String, String> attributes) {
        // Create a new HashMap to avoid external reference modification
        this.attributes = new HashMap<>(attributes);
    }

    /**
     * Add a single attribute to the message attributes.
     *
     * @param key   The attribute key
     * @param value The attribute value
     * @return This object for method chaining
     */
    public SqsMessage addAttribute(String key, String value) {
        this.attributes.put(key, value);
        return this;
    }

    /**
     * Get the additional message attributes.
     * Returns an unmodifiable view of the message attributes to prevent external modification.
     *
     * @return Unmodifiable map of additional message attributes
     */
    public Map<String, Object> getMessageAttributes() {
        return Collections.unmodifiableMap(messageAttributes);
    }

    /**
     * Set the additional message attributes.
     *
     * @param messageAttributes The message attributes map to set
     */
    public void setMessageAttributes(Map<String, Object> messageAttributes) {
        // Create a new HashMap to avoid external reference modification
        this.messageAttributes = new HashMap<>(messageAttributes);
    }

    /**
     * Add a single message attribute to the message attributes map.
     *
     * @param key   The message attribute key
     * @param value The message attribute value
     * @return This object for method chaining
     */
    public SqsMessage addMessageAttribute(String key, Object value) {
        this.messageAttributes.put(key, value);
        return this;
    }

    /**
     * Check if the message has a non-empty body.
     *
     * @return true if the body is not null and not empty, false otherwise
     */
    public boolean hasBody() {
        return body != null && !body.isEmpty();
    }

    /**
     * Clear all attributes and message attributes.
     * This is useful when reusing the same message object for different messages.
     *
     * @return This object for method chaining
     */
    public SqsMessage clearAttributes() {
        this.attributes.clear();
        this.messageAttributes.clear();
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SqsMessage that = (SqsMessage) o;
        return Objects.equals(messageId, that.messageId) &&
               Objects.equals(receiptHandle, that.receiptHandle) &&
               Objects.equals(body, that.body) &&
               Objects.equals(queueUrl, that.queueUrl) &&
               Objects.equals(attributes, that.attributes) &&
               Objects.equals(messageAttributes, that.messageAttributes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(messageId, receiptHandle, body, queueUrl, attributes, messageAttributes);
    }

    @Override
    public String toString() {
        return "SqsMessage{" +
                "messageId='" + messageId + '\'' +
                ", receiptHandle='" + (receiptHandle != null ? receiptHandle.substring(0, Math.min(10, receiptHandle.length())) + "..." : null) + '\'' +
                ", body='" + (body != null ? (body.length() > 20 ? body.substring(0, 17) + "..." : body) : null) + '\'' +
                ", queueUrl='" + queueUrl + '\'' +
                ", attributesCount=" + attributes.size() +
                ", messageAttributesCount=" + messageAttributes.size() +
                '}';
    }
}