package com.gradlemedium204.awsintegration.service;

import java.util.Map;

/**
 * Interface defining contract for message publishing operations.
 * 
 * This interface provides methods to publish messages to topics with
 * different options like subject and attributes. Implementations would
 * typically connect to a message broker service like AWS SNS.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public interface MessagePublisher {
    
    /**
     * Publish a message to a topic.
     * 
     * @param topicArn The ARN (Amazon Resource Name) of the topic to publish to
     * @param message The message content to be published
     * @return The message ID of the published message
     * @throws RuntimeException if publishing fails
     */
    String publish(String topicArn, String message);
    
    /**
     * Publish a message with subject to a topic.
     * The subject can be used for filtering messages or for email notifications.
     * 
     * @param topicArn The ARN (Amazon Resource Name) of the topic to publish to
     * @param subject The subject of the message
     * @param message The message content to be published
     * @return The message ID of the published message
     * @throws RuntimeException if publishing fails
     */
    String publishWithSubject(String topicArn, String subject, String message);
    
    /**
     * Publish a message with attributes to a topic.
     * Message attributes provide structured metadata items about the message.
     * 
     * @param topicArn The ARN (Amazon Resource Name) of the topic to publish to
     * @param message The message content to be published
     * @param attributes Map of attribute name to attribute value
     * @return The message ID of the published message
     * @throws RuntimeException if publishing fails or if attributes are invalid
     * 
     * @todo Consider adding validation for attribute types and sizes
     * @todo Add support for binary attributes
     */
    String publishWithAttributes(String topicArn, String message, Map<String, Object> attributes);
}