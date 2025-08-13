package com.gradlemedium204.awsintegration.service;

import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.CreateTopicRequest;
import com.amazonaws.services.sns.model.CreateTopicResult;
import com.amazonaws.services.sns.model.MessageAttributeValue;
import com.amazonaws.services.sns.model.PublishRequest;
import com.amazonaws.services.sns.model.PublishResult;
import com.amazonaws.services.sns.model.SubscribeRequest;
import com.amazonaws.services.sns.model.SubscribeResult;
import com.gradlemedium204.awsintegration.config.AwsProperties;
import com.gradlemedium204.awsintegration.exception.SnsException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service class for SNS operations including topic publishing and subscription management.
 * This class provides methods to publish messages to SNS topics, create new topics,
 * and manage subscriptions to SNS topics.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Service
public class SnsService implements MessagePublisher {
    
    private static final Logger logger = LoggerFactory.getLogger(SnsService.class);
    
    private final AmazonSNS snsClient;
    private final AwsProperties awsProperties;
    
    /**
     * Constructor for SnsService.
     * 
     * @param snsClient AWS SNS client
     * @param awsProperties AWS configuration properties
     */
    @Autowired
    public SnsService(AmazonSNS snsClient, AwsProperties awsProperties) {
        this.snsClient = snsClient;
        this.awsProperties = awsProperties;
        logger.info("SnsService initialized with region: {}", awsProperties.getRegion());
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String publish(String topicArn, String message) {
        try {
            logger.debug("Publishing message to topic {}", topicArn);
            
            PublishRequest publishRequest = new PublishRequest()
                    .withTopicArn(topicArn)
                    .withMessage(message);
            
            PublishResult result = snsClient.publish(publishRequest);
            String messageId = result.getMessageId();
            
            logger.debug("Message published successfully with ID: {}", messageId);
            return messageId;
        } catch (Exception e) {
            logger.error("Failed to publish message to topic {}", topicArn, e);
            throw new SnsException("Failed to publish message to SNS topic", e, topicArn);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String publishWithSubject(String topicArn, String subject, String message) {
        try {
            logger.debug("Publishing message with subject '{}' to topic {}", subject, topicArn);
            
            PublishRequest publishRequest = new PublishRequest()
                    .withTopicArn(topicArn)
                    .withMessage(message)
                    .withSubject(subject);
            
            PublishResult result = snsClient.publish(publishRequest);
            String messageId = result.getMessageId();
            
            logger.debug("Message with subject published successfully with ID: {}", messageId);
            return messageId;
        } catch (Exception e) {
            logger.error("Failed to publish message with subject to topic {}", topicArn, e);
            throw new SnsException("Failed to publish message with subject to SNS topic", e, topicArn);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String publishWithAttributes(String topicArn, String message, Map<String, Object> attributes) {
        try {
            logger.debug("Publishing message with {} attributes to topic {}", 
                    attributes != null ? attributes.size() : 0, topicArn);
            
            PublishRequest publishRequest = new PublishRequest()
                    .withTopicArn(topicArn)
                    .withMessage(message);
            
            // Convert generic attributes map to SNS message attributes
            if (attributes != null && !attributes.isEmpty()) {
                Map<String, MessageAttributeValue> messageAttributes = convertToMessageAttributes(attributes);
                publishRequest.withMessageAttributes(messageAttributes);
            }
            
            PublishResult result = snsClient.publish(publishRequest);
            String messageId = result.getMessageId();
            
            logger.debug("Message with attributes published successfully with ID: {}", messageId);
            return messageId;
        } catch (Exception e) {
            logger.error("Failed to publish message with attributes to topic {}", topicArn, e);
            throw new SnsException("Failed to publish message with attributes to SNS topic", e, topicArn);
        }
    }
    
    /**
     * Create a new SNS topic.
     * 
     * @param topicName The name of the topic to create
     * @return The ARN of the created topic
     * @throws SnsException if topic creation fails
     */
    public String createTopic(String topicName) {
        try {
            logger.info("Creating SNS topic with name: {}", topicName);
            
            CreateTopicRequest createTopicRequest = new CreateTopicRequest(topicName);
            CreateTopicResult result = snsClient.createTopic(createTopicRequest);
            String topicArn = result.getTopicArn();
            
            logger.info("SNS topic created successfully with ARN: {}", topicArn);
            return topicArn;
        } catch (Exception e) {
            logger.error("Failed to create SNS topic with name {}", topicName, e);
            throw new SnsException("Failed to create SNS topic: " + topicName, e, null);
        }
    }
    
    /**
     * Subscribe to an SNS topic.
     * 
     * @param topicArn The ARN of the topic to subscribe to
     * @param protocol The protocol to use (http, https, email, sms, sqs, lambda, etc.)
     * @param endpoint The endpoint that receives messages from the topic
     * @return The ARN of the subscription
     * @throws SnsException if subscription fails
     */
    public String subscribe(String topicArn, String protocol, String endpoint) {
        try {
            logger.info("Subscribing {} endpoint {} to topic {}", protocol, endpoint, topicArn);
            
            SubscribeRequest subscribeRequest = new SubscribeRequest()
                    .withTopicArn(topicArn)
                    .withProtocol(protocol)
                    .withEndpoint(endpoint);
            
            SubscribeResult result = snsClient.subscribe(subscribeRequest);
            String subscriptionArn = result.getSubscriptionArn();
            
            logger.info("Subscription created successfully with ARN: {}", subscriptionArn);
            return subscriptionArn;
        } catch (Exception e) {
            logger.error("Failed to subscribe {} endpoint {} to topic {}", protocol, endpoint, topicArn, e);
            throw new SnsException("Failed to subscribe to SNS topic", e, topicArn);
        }
    }
    
    /**
     * Convert generic object attributes to SNS message attributes.
     * 
     * @param attributes Map of attribute name to attribute value
     * @return Map of SNS message attributes
     */
    private Map<String, MessageAttributeValue> convertToMessageAttributes(Map<String, Object> attributes) {
        Map<String, MessageAttributeValue> messageAttributes = new HashMap<>();
        
        for (Map.Entry<String, Object> entry : attributes.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            if (value == null) {
                logger.warn("Skipping null attribute value for key: {}", key);
                continue;
            }
            
            MessageAttributeValue attributeValue = new MessageAttributeValue();
            
            if (value instanceof String) {
                attributeValue.setDataType("String");
                attributeValue.setStringValue((String) value);
            } else if (value instanceof Number) {
                attributeValue.setDataType("Number");
                attributeValue.setStringValue(value.toString());
            } else if (value instanceof Boolean) {
                // SNS doesn't have native boolean, use String representation
                attributeValue.setDataType("String.boolean");
                attributeValue.setStringValue(value.toString());
            } else {
                // For all other types, use string representation
                // TODO: Add support for binary attributes
                attributeValue.setDataType("String");
                attributeValue.setStringValue(value.toString());
                logger.warn("Converting unsupported attribute type to string for key: {}", key);
            }
            
            messageAttributes.put(key, attributeValue);
        }
        
        return messageAttributes;
    }
    
    /**
     * Check if SNS client is configured and available.
     * 
     * @return true if SNS client is available and responding, false otherwise
     */
    public boolean isAvailable() {
        try {
            // Perform a simple operation to check if SNS is accessible
            snsClient.listTopics();
            return true;
        } catch (Exception e) {
            logger.warn("SNS service is not available", e);
            return false;
        }
    }
    
    /**
     * Get the AWS region configured for this service.
     * 
     * @return the configured AWS region
     */
    public String getConfiguredRegion() {
        return awsProperties.getRegion();
    }
    
    /**
     * FIXME: Add retry mechanism for transient SNS errors
     * TODO: Implement batch publishing for better performance
     * TODO: Add support for message filtering with attributes
     */
}