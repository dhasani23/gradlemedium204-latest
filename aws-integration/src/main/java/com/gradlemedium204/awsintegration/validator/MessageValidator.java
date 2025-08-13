package com.gradlemedium204.awsintegration.validator;

import com.gradlemedium204.awsintegration.model.DynamoDbItem;
import com.gradlemedium204.awsintegration.model.SnsMessage;
import com.gradlemedium204.awsintegration.model.SqsMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Validator class for AWS message format and content validation.
 * This class provides validation methods for various AWS service message types
 * including SNS messages, SQS messages, and DynamoDB items.
 */
public class MessageValidator {
    
    private static final Logger logger = Logger.getLogger(MessageValidator.class.getName());
    
    /**
     * Maximum allowed message size in bytes
     */
    private final int maxMessageSize;

    /**
     * Default constructor with a predefined maximum message size of 256KB.
     */
    public MessageValidator() {
        this(262144); // Default 256KB
    }
    
    /**
     * Constructor with a specified maximum message size.
     * 
     * @param maxMessageSize Maximum allowed message size in bytes
     */
    public MessageValidator(int maxMessageSize) {
        if (maxMessageSize <= 0) {
            throw new IllegalArgumentException("Maximum message size must be greater than zero");
        }
        this.maxMessageSize = maxMessageSize;
    }
    
    /**
     * Validate SNS message format and content.
     * 
     * @param message The SNS message to validate
     * @return true if the message is valid, false otherwise
     */
    public boolean validateSnsMessage(SnsMessage message) {
        if (message == null) {
            logger.log(Level.WARNING, "Cannot validate null SNS message");
            return false;
        }
        
        List<String> validationErrors = new ArrayList<>();
        
        // Check required fields
        if (message.getTopicArn() == null || message.getTopicArn().isEmpty()) {
            validationErrors.add("Topic ARN is required");
        }
        
        if (message.getMessage() == null) {
            validationErrors.add("Message content cannot be null");
        } else if (message.getMessage().isEmpty()) {
            validationErrors.add("Message content cannot be empty");
        } else if (message.getMessage().length() > maxMessageSize) {
            validationErrors.add("Message content exceeds maximum allowed size of " + maxMessageSize + " bytes");
        }
        
        // Optional but commonly expected field
        if (message.getMessageId() == null || message.getMessageId().isEmpty()) {
            validationErrors.add("Message ID is required");
        }
        
        // Check timestamp
        if (message.getTimestamp() == null) {
            validationErrors.add("Message timestamp cannot be null");
        }
        
        // Log validation errors
        if (!validationErrors.isEmpty()) {
            logger.log(Level.WARNING, "SNS message validation failed: {0}", String.join(", ", validationErrors));
            return false;
        }
        
        // Validate message attributes if present
        Map<String, Object> attributes = message.getMessageAttributes();
        if (attributes != null && !attributes.isEmpty()) {
            for (Map.Entry<String, Object> entry : attributes.entrySet()) {
                if (entry.getKey() == null || entry.getKey().isEmpty()) {
                    logger.log(Level.WARNING, "SNS message contains attribute with null or empty key");
                    return false;
                }
                
                // Check for null values
                if (entry.getValue() == null) {
                    logger.log(Level.WARNING, "SNS message attribute '{0}' has null value", entry.getKey());
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Validate SQS message format and content.
     * 
     * @param message The SQS message to validate
     * @return true if the message is valid, false otherwise
     */
    public boolean validateSqsMessage(SqsMessage message) {
        if (message == null) {
            logger.log(Level.WARNING, "Cannot validate null SQS message");
            return false;
        }
        
        List<String> validationErrors = new ArrayList<>();
        
        // Check required fields
        if (message.getBody() == null) {
            validationErrors.add("Message body cannot be null");
        } else if (message.getBody().isEmpty()) {
            validationErrors.add("Message body cannot be empty");
        } else if (message.getBody().length() > maxMessageSize) {
            validationErrors.add("Message body exceeds maximum allowed size of " + maxMessageSize + " bytes");
        }
        
        if (message.getQueueUrl() == null || message.getQueueUrl().isEmpty()) {
            validationErrors.add("Queue URL is required");
        }
        
        // Receipt handle is required for received messages but not for new ones
        if (message.getMessageId() != null && !message.getMessageId().isEmpty() && 
            (message.getReceiptHandle() == null || message.getReceiptHandle().isEmpty())) {
            validationErrors.add("Receipt handle is required for received messages");
        }
        
        // Log validation errors
        if (!validationErrors.isEmpty()) {
            logger.log(Level.WARNING, "SQS message validation failed: {0}", String.join(", ", validationErrors));
            return false;
        }
        
        // Validate message attributes if present
        Map<String, String> attributes = message.getAttributes();
        if (attributes != null && !attributes.isEmpty()) {
            for (Map.Entry<String, String> entry : attributes.entrySet()) {
                if (entry.getKey() == null || entry.getKey().isEmpty()) {
                    logger.log(Level.WARNING, "SQS message contains attribute with null or empty key");
                    return false;
                }
            }
        }
        
        // Validate message attributes map
        Map<String, Object> messageAttributes = message.getMessageAttributes();
        if (messageAttributes != null && !messageAttributes.isEmpty()) {
            for (Map.Entry<String, Object> entry : messageAttributes.entrySet()) {
                if (entry.getKey() == null || entry.getKey().isEmpty()) {
                    logger.log(Level.WARNING, "SQS message contains message attribute with null or empty key");
                    return false;
                }
                
                if (entry.getValue() == null) {
                    logger.log(Level.WARNING, "SQS message attribute '{0}' has null value", entry.getKey());
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Validate DynamoDB item structure.
     * 
     * @param item The DynamoDB item to validate
     * @return true if the item is valid, false otherwise
     */
    public boolean validateDynamoDbItem(DynamoDbItem item) {
        if (item == null) {
            logger.log(Level.WARNING, "Cannot validate null DynamoDB item");
            return false;
        }
        
        List<String> validationErrors = new ArrayList<>();
        
        // Check required fields
        if (item.getTableName() == null || item.getTableName().isEmpty()) {
            validationErrors.add("Table name is required");
        }
        
        if (item.getPartitionKey() == null || item.getPartitionKey().isEmpty()) {
            validationErrors.add("Partition key is required");
        }
        
        // Sort key is optional based on table design
        // No validation needed here
        
        // Validate attributes map
        Map<String, Object> attributes = item.getAttributes();
        if (attributes == null || attributes.isEmpty()) {
            validationErrors.add("DynamoDB item must have at least one attribute");
        } else {
            // Check for null keys or values
            for (Map.Entry<String, Object> entry : attributes.entrySet()) {
                if (entry.getKey() == null || entry.getKey().isEmpty()) {
                    validationErrors.add("DynamoDB item contains attribute with null or empty key");
                    break;
                }
                
                // Check if total size of attributes exceeds maximum
                // This is a simplistic approach - real implementations would need more sophisticated size calculation
                if (entry.getValue() != null && entry.getValue().toString().length() > maxMessageSize) {
                    validationErrors.add("Attribute '" + entry.getKey() + "' exceeds maximum allowed size");
                    break;
                }
            }
        }
        
        // Version is optional but if present should be positive
        if (item.getVersion() != null && item.getVersion() <= 0) {
            validationErrors.add("Version must be a positive number");
        }
        
        // Log validation errors
        if (!validationErrors.isEmpty()) {
            logger.log(Level.WARNING, "DynamoDB item validation failed: {0}", String.join(", ", validationErrors));
            return false;
        }
        
        return true;
    }
    
    /**
     * Get the maximum allowed message size.
     * 
     * @return The maximum message size in bytes
     */
    public int getMaxMessageSize() {
        return maxMessageSize;
    }
    
    /**
     * Check if a string exceeds the maximum allowed size.
     * 
     * @param content The string content to check
     * @return true if the content exceeds the maximum size, false otherwise
     */
    private boolean exceedsMaxSize(String content) {
        if (content == null) {
            return false;
        }
        
        // FIXME: This is a simplistic approach that doesn't account for character encoding
        // A more accurate implementation would use getBytes().length
        return content.length() > maxMessageSize;
    }
    
    /**
     * Check for common message format issues.
     * 
     * @param content The message content to check
     * @return A list of validation issues, empty if no issues found
     */
    private List<String> checkCommonMessageIssues(String content) {
        List<String> issues = new ArrayList<>();
        
        if (content == null) {
            issues.add("Content is null");
            return issues;
        }
        
        if (content.isEmpty()) {
            issues.add("Content is empty");
        }
        
        if (exceedsMaxSize(content)) {
            issues.add("Content exceeds maximum allowed size of " + maxMessageSize + " bytes");
        }
        
        // TODO: Add more sophisticated content validation like JSON structure validation
        
        return issues;
    }
}