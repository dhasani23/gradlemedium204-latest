package com.gradlemedium204.awsintegration.service;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.*;
import com.gradlemedium204.awsintegration.config.AwsProperties;
import com.gradlemedium204.awsintegration.exception.SqsException;
import com.gradlemedium204.awsintegration.model.SqsMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service class for SQS operations including message sending, receiving, and queue management.
 * This service provides methods to interact with Amazon Simple Queue Service (SQS)
 * for message-oriented middleware operations.
 */
@Service
public class SqsService implements MessageQueue {
    
    private static final Logger LOGGER = Logger.getLogger(SqsService.class.getName());
    
    /**
     * Maximum number of messages to retrieve in a single receive request
     */
    private static final int MAX_MESSAGES_PER_REQUEST = 10;
    
    /**
     * Default visibility timeout for received messages (in seconds)
     */
    private static final int DEFAULT_VISIBILITY_TIMEOUT = 30;
    
    /**
     * Default message retention period (in seconds) - 4 days
     */
    private static final int DEFAULT_MESSAGE_RETENTION_PERIOD = 345600;

    /**
     * SQS client for AWS operations
     */
    private final AmazonSQS sqsClient;
    
    /**
     * AWS configuration properties
     */
    private final AwsProperties awsProperties;

    /**
     * Creates a new SQS service with the specified client and properties.
     *
     * @param sqsClient     the Amazon SQS client
     * @param awsProperties AWS configuration properties
     */
    @Autowired
    public SqsService(AmazonSQS sqsClient, AwsProperties awsProperties) {
        this.sqsClient = sqsClient;
        this.awsProperties = awsProperties;
    }

    /**
     * Sends a message to the specified SQS queue.
     *
     * @param queueUrl    The URL of the queue where message should be sent
     * @param messageBody The content of the message to be sent
     * @return The message ID if the send operation was successful
     * @throws SqsException if the operation fails
     */
    @Override
    public String sendMessage(String queueUrl, String messageBody) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        if (messageBody == null || messageBody.isEmpty()) {
            throw new IllegalArgumentException("Message body cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.INFO, "Sending message to SQS queue: {0}", queueUrl);
            
            SendMessageRequest sendMessageRequest = new SendMessageRequest()
                    .withQueueUrl(queueUrl)
                    .withMessageBody(messageBody);
            
            SendMessageResult result = sqsClient.sendMessage(sendMessageRequest);
            
            LOGGER.log(Level.INFO, "Successfully sent message with ID: {0}", result.getMessageId());
            return result.getMessageId();
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to send message to SQS queue: {0}", ase.getMessage());
            throw new SqsException("Failed to send message to SQS queue: " + ase.getMessage(), 
                    ase.getErrorCode(), queueUrl);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when sending message to SQS queue: {0}", e.getMessage());
            throw new SqsException("Unexpected error when sending message to SQS queue: " + e.getMessage(), e, queueUrl);
        }
    }

    /**
     * Receives messages from the specified SQS queue.
     *
     * @param queueUrl The URL of the queue from which to receive messages
     * @return A list of SqsMessage objects representing the received messages
     *         (may be empty if no messages are available)
     * @throws SqsException if the operation fails
     */
    @Override
    public List<SqsMessage> receiveMessages(String queueUrl) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.INFO, "Receiving messages from SQS queue: {0}", queueUrl);
            
            ReceiveMessageRequest receiveMessageRequest = new ReceiveMessageRequest()
                    .withQueueUrl(queueUrl)
                    .withMaxNumberOfMessages(MAX_MESSAGES_PER_REQUEST)
                    .withVisibilityTimeout(DEFAULT_VISIBILITY_TIMEOUT)
                    .withWaitTimeSeconds(5)  // Long polling
                    .withAttributeNames("All");
            
            List<Message> awsMessages = sqsClient.receiveMessage(receiveMessageRequest).getMessages();
            List<SqsMessage> sqsMessages = new ArrayList<>();
            
            for (Message awsMessage : awsMessages) {
                SqsMessage sqsMessage = new SqsMessage(awsMessage.getBody(), queueUrl);
                sqsMessage.setMessageId(awsMessage.getMessageId());
                sqsMessage.setReceiptHandle(awsMessage.getReceiptHandle());
                
                // Add message attributes
                if (awsMessage.getAttributes() != null) {
                    sqsMessage.setAttributes(awsMessage.getAttributes());
                }
                
                sqsMessages.add(sqsMessage);
            }
            
            LOGGER.log(Level.INFO, "Received {0} messages from SQS queue", sqsMessages.size());
            return sqsMessages;
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to receive messages from SQS queue: {0}", ase.getMessage());
            throw new SqsException("Failed to receive messages from SQS queue: " + ase.getMessage(), 
                    ase.getErrorCode(), queueUrl);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when receiving messages from SQS queue: {0}", e.getMessage());
            throw new SqsException("Unexpected error when receiving messages from SQS queue: " + e.getMessage(), e, queueUrl);
        }
    }

    /**
     * Deletes a message from the specified SQS queue using its receipt handle.
     *
     * @param queueUrl      The URL of the queue from which the message should be deleted
     * @param receiptHandle The receipt handle of the message to delete
     * @throws SqsException if the operation fails
     */
    @Override
    public void deleteMessage(String queueUrl, String receiptHandle) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        if (receiptHandle == null || receiptHandle.isEmpty()) {
            throw new IllegalArgumentException("Receipt handle cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.INFO, "Deleting message from SQS queue: {0}", queueUrl);
            
            DeleteMessageRequest deleteMessageRequest = new DeleteMessageRequest()
                    .withQueueUrl(queueUrl)
                    .withReceiptHandle(receiptHandle);
            
            sqsClient.deleteMessage(deleteMessageRequest);
            
            LOGGER.log(Level.INFO, "Successfully deleted message from SQS queue");
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to delete message from SQS queue: {0}", ase.getMessage());
            throw new SqsException("Failed to delete message from SQS queue: " + ase.getMessage(), 
                    ase.getErrorCode(), queueUrl);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when deleting message from SQS queue: {0}", e.getMessage());
            throw new SqsException("Unexpected error when deleting message from SQS queue: " + e.getMessage(), e, queueUrl);
        }
    }

    /**
     * Creates a new SQS queue with the given name.
     * 
     * @param queueName The name of the queue to create
     * @return The URL of the created queue
     * @throws SqsException if the operation fails
     */
    public String createQueue(String queueName) {
        if (queueName == null || queueName.isEmpty()) {
            throw new IllegalArgumentException("Queue name cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.INFO, "Creating SQS queue: {0}", queueName);
            
            Map<String, String> attributes = new HashMap<>();
            attributes.put("MessageRetentionPeriod", String.valueOf(DEFAULT_MESSAGE_RETENTION_PERIOD));
            
            CreateQueueRequest createQueueRequest = new CreateQueueRequest()
                    .withQueueName(queueName)
                    .withAttributes(attributes);
            
            CreateQueueResult result = sqsClient.createQueue(createQueueRequest);
            
            String queueUrl = result.getQueueUrl();
            LOGGER.log(Level.INFO, "Successfully created SQS queue: {0} with URL: {1}", 
                    new Object[]{queueName, queueUrl});
            
            return queueUrl;
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to create SQS queue: {0}", ase.getMessage());
            throw new SqsException("Failed to create SQS queue '" + queueName + "': " + ase.getMessage(), 
                    ase.getErrorCode(), null);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when creating SQS queue: {0}", e.getMessage());
            throw new SqsException("Unexpected error when creating SQS queue '" + queueName + "': " + e.getMessage(), e, null);
        }
    }
    
    /**
     * Gets the attributes of the specified queue.
     *
     * @param queueUrl The URL of the queue whose attributes should be retrieved
     * @return A map containing the attribute names and values
     * @throws SqsException if the operation fails
     */
    @Override
    public Map<String, String> getQueueAttributes(String queueUrl) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.INFO, "Getting attributes for SQS queue: {0}", queueUrl);
            
            GetQueueAttributesRequest getQueueAttributesRequest = new GetQueueAttributesRequest()
                    .withQueueUrl(queueUrl)
                    .withAttributeNames("All");
            
            GetQueueAttributesResult result = sqsClient.getQueueAttributes(getQueueAttributesRequest);
            
            Map<String, String> attributes = result.getAttributes();
            LOGGER.log(Level.INFO, "Successfully retrieved {0} attributes for SQS queue", 
                    attributes.size());
            
            return attributes;
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to get SQS queue attributes: {0}", ase.getMessage());
            throw new SqsException("Failed to get SQS queue attributes: " + ase.getMessage(), 
                    ase.getErrorCode(), queueUrl);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when getting SQS queue attributes: {0}", e.getMessage());
            throw new SqsException("Unexpected error when getting SQS queue attributes: " + e.getMessage(), e, queueUrl);
        }
    }
    
    /**
     * Sends a message with a delay to the specified SQS queue.
     *
     * @param queueUrl    The URL of the queue where message should be sent
     * @param messageBody The content of the message to be sent
     * @param delaySeconds The time in seconds to delay the message
     * @return The message ID if the send operation was successful
     * @throws SqsException if the operation fails
     */
    public String sendMessageWithDelay(String queueUrl, String messageBody, Integer delaySeconds) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        if (messageBody == null || messageBody.isEmpty()) {
            throw new IllegalArgumentException("Message body cannot be null or empty");
        }
        
        if (delaySeconds == null || delaySeconds < 0) {
            throw new IllegalArgumentException("Delay seconds must be a non-negative integer");
        }
        
        try {
            LOGGER.log(Level.INFO, "Sending delayed message to SQS queue: {0}", queueUrl);
            
            SendMessageRequest sendMessageRequest = new SendMessageRequest()
                    .withQueueUrl(queueUrl)
                    .withMessageBody(messageBody)
                    .withDelaySeconds(delaySeconds);
            
            SendMessageResult result = sqsClient.sendMessage(sendMessageRequest);
            
            LOGGER.log(Level.INFO, "Successfully sent delayed message with ID: {0}", result.getMessageId());
            return result.getMessageId();
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to send delayed message to SQS queue: {0}", ase.getMessage());
            throw new SqsException("Failed to send delayed message to SQS queue: " + ase.getMessage(), 
                    ase.getErrorCode(), queueUrl);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when sending delayed message to SQS queue: {0}", e.getMessage());
            throw new SqsException("Unexpected error when sending delayed message to SQS queue: " + e.getMessage(), e, queueUrl);
        }
    }
    
    /**
     * Purges all messages from the specified SQS queue.
     *
     * @param queueUrl The URL of the queue to purge
     * @throws SqsException if the operation fails
     */
    public void purgeQueue(String queueUrl) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.WARNING, "Purging all messages from SQS queue: {0}", queueUrl);
            
            PurgeQueueRequest purgeQueueRequest = new PurgeQueueRequest(queueUrl);
            sqsClient.purgeQueue(purgeQueueRequest);
            
            LOGGER.log(Level.INFO, "Successfully purged all messages from SQS queue");
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to purge SQS queue: {0}", ase.getMessage());
            throw new SqsException("Failed to purge SQS queue: " + ase.getMessage(), 
                    ase.getErrorCode(), queueUrl);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when purging SQS queue: {0}", e.getMessage());
            throw new SqsException("Unexpected error when purging SQS queue: " + e.getMessage(), e, queueUrl);
        }
    }
    
    /**
     * Deletes the specified SQS queue.
     *
     * @param queueUrl The URL of the queue to delete
     * @throws SqsException if the operation fails
     */
    public void deleteQueue(String queueUrl) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.WARNING, "Deleting SQS queue: {0}", queueUrl);
            
            DeleteQueueRequest deleteQueueRequest = new DeleteQueueRequest(queueUrl);
            sqsClient.deleteQueue(deleteQueueRequest);
            
            LOGGER.log(Level.INFO, "Successfully deleted SQS queue");
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to delete SQS queue: {0}", ase.getMessage());
            throw new SqsException("Failed to delete SQS queue: " + ase.getMessage(), 
                    ase.getErrorCode(), queueUrl);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when deleting SQS queue: {0}", e.getMessage());
            throw new SqsException("Unexpected error when deleting SQS queue: " + e.getMessage(), e, queueUrl);
        }
    }
    
    /**
     * Gets the URL of a queue by its name.
     *
     * @param queueName The name of the queue
     * @return The URL of the queue
     * @throws SqsException if the operation fails or the queue doesn't exist
     */
    public String getQueueUrl(String queueName) {
        if (queueName == null || queueName.isEmpty()) {
            throw new IllegalArgumentException("Queue name cannot be null or empty");
        }
        
        try {
            LOGGER.log(Level.INFO, "Getting URL for SQS queue: {0}", queueName);
            
            GetQueueUrlRequest getQueueUrlRequest = new GetQueueUrlRequest(queueName);
            GetQueueUrlResult result = sqsClient.getQueueUrl(getQueueUrlRequest);
            
            String queueUrl = result.getQueueUrl();
            LOGGER.log(Level.INFO, "Successfully retrieved URL for SQS queue: {0}", queueUrl);
            
            return queueUrl;
        } catch (QueueDoesNotExistException qne) {
            LOGGER.log(Level.WARNING, "SQS queue does not exist: {0}", queueName);
            throw new SqsException("SQS queue does not exist: " + queueName, qne, null);
        } catch (AmazonServiceException ase) {
            LOGGER.log(Level.SEVERE, "Failed to get SQS queue URL: {0}", ase.getMessage());
            throw new SqsException("Failed to get SQS queue URL for '" + queueName + "': " + ase.getMessage(), 
                    ase.getErrorCode(), null);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error when getting SQS queue URL: {0}", e.getMessage());
            throw new SqsException("Unexpected error when getting SQS queue URL for '" + queueName + "': " + e.getMessage(), 
                    e, null);
        }
    }
    
    // TODO: Add methods for batch operations (sendMessageBatch, deleteMessageBatch) to improve throughput
    
    // TODO: Add support for message attributes in send operations
    
    // FIXME: Implement proper error handling for specific SQS error codes
    
    // FIXME: Add support for configurable visibility timeout in receive operations
    
    /**
     * Checks if the SQS service is available by making a simple API call.
     * 
     * @return true if the service is available, false otherwise
     */
    public boolean isAvailable() {
        try {
            // Try to list queues as a simple way to check if SQS is available
            sqsClient.listQueues();
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "SQS service is not available: {0}", e.getMessage());
            return false;
        }
    }
}