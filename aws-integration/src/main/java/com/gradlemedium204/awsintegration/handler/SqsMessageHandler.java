package com.gradlemedium204.awsintegration.handler;

import com.gradlemedium204.awsintegration.exception.SqsException;
import com.gradlemedium204.awsintegration.model.SqsMessage;
import com.gradlemedium204.awsintegration.service.SqsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handler class for processing SQS messages and managing message lifecycle.
 * This class handles the business logic related to SQS message processing
 * and determines whether messages should be deleted or re-queued based on processing results.
 */
@Component
public class SqsMessageHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqsMessageHandler.class);
    
    private final SqsService sqsService;
    
    // Track processing statistics for monitoring
    private final AtomicInteger processedMessageCount = new AtomicInteger(0);
    private final AtomicInteger failedMessageCount = new AtomicInteger(0);
    
    /**
     * Constructor with required dependencies.
     * 
     * @param sqsService SQS service for message operations
     */
    @Autowired
    public SqsMessageHandler(SqsService sqsService) {
        this.sqsService = sqsService;
    }
    
    /**
     * Handle incoming SQS message by processing it and managing its lifecycle.
     * If message processing is successful, the message will be deleted from the queue.
     * If processing fails, the message will be left in the queue for retry (visibility timeout handling).
     *
     * @param message SQS message to handle
     * @throws SqsException if there is an error during message handling
     */
    public void handleMessage(SqsMessage message) {
        LOGGER.debug("Handling SQS message with ID: {}", message.getMessageId());
        
        try {
            boolean processSuccess = processMessage(message);
            
            if (processSuccess) {
                LOGGER.debug("Message processed successfully, deleting from queue");
                sqsService.deleteMessage(message.getQueueUrl(), message.getReceiptHandle());
                processedMessageCount.incrementAndGet();
            } else {
                // Processing failed but no exception thrown - let visibility timeout expire for retry
                LOGGER.warn("Failed to process message with ID: {}, will retry later", 
                        message.getMessageId());
                failedMessageCount.incrementAndGet();
            }
        } catch (Exception e) {
            LOGGER.error("Error handling SQS message: {}", e.getMessage(), e);
            failedMessageCount.incrementAndGet();
            throw new SqsException("Failed to handle SQS message: " + e.getMessage(), message.getQueueUrl());
        }
    }
    
    /**
     * Process SQS message and return success status.
     * This method contains the core business logic for handling different message types.
     *
     * @param message SQS message to process
     * @return true if processing was successful, false otherwise
     */
    public boolean processMessage(SqsMessage message) {
        LOGGER.debug("Processing SQS message with body: {}", message.getBody());
        
        try {
            // TODO: Implement message type detection and routing
            String messageBody = message.getBody();
            
            // Check if message has content
            if (messageBody == null || messageBody.isEmpty()) {
                LOGGER.warn("Empty message received, cannot process");
                return false;
            }
            
            // FIXME: Add proper message format validation
            
            if (message.getAttributes() != null && !message.getAttributes().isEmpty()) {
                // Process message with attributes
                return processMessageWithAttributes(message);
            } else {
                // Process simple message
                return processSimpleMessage(message);
            }
        } catch (Exception e) {
            LOGGER.error("Error processing message: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Process a message with attributes.
     *
     * @param message SQS message with attributes
     * @return true if processing was successful, false otherwise
     */
    private boolean processMessageWithAttributes(SqsMessage message) {
        LOGGER.debug("Processing message with attributes");
        
        // TODO: Implement attribute-based message processing logic
        
        // Example implementation - check for message type attribute
        if (message.getAttributes().containsKey("MessageType")) {
            String messageType = message.getAttributes().get("MessageType");
            
            // Route based on message type
            switch (messageType) {
                case "NOTIFICATION":
                    return processNotification(message);
                case "REQUEST":
                    return processRequest(message);
                case "RESPONSE":
                    return processResponse(message);
                default:
                    LOGGER.warn("Unknown message type: {}", messageType);
                    return false;
            }
        }
        
        // Default processing for messages with attributes but no specific type
        return true;
    }
    
    /**
     * Process a simple message without special attributes.
     *
     * @param message SQS message without special attributes
     * @return true if processing was successful, false otherwise
     */
    private boolean processSimpleMessage(SqsMessage message) {
        LOGGER.debug("Processing simple message");
        
        // TODO: Implement simple message processing logic
        
        // Example implementation - simply log the message content
        LOGGER.info("Processed simple message: {}", message.getBody());
        
        return true;
    }
    
    /**
     * Process a notification type message.
     *
     * @param message Notification message
     * @return true if processing was successful, false otherwise
     */
    private boolean processNotification(SqsMessage message) {
        // TODO: Implement notification handling logic
        LOGGER.info("Processing notification: {}", message.getBody());
        return true;
    }
    
    /**
     * Process a request type message.
     *
     * @param message Request message
     * @return true if processing was successful, false otherwise
     */
    private boolean processRequest(SqsMessage message) {
        // TODO: Implement request handling logic
        LOGGER.info("Processing request: {}", message.getBody());
        return true;
    }
    
    /**
     * Process a response type message.
     *
     * @param message Response message
     * @return true if processing was successful, false otherwise
     */
    private boolean processResponse(SqsMessage message) {
        // TODO: Implement response handling logic
        LOGGER.info("Processing response: {}", message.getBody());
        return true;
    }
    
    /**
     * Get the number of successfully processed messages.
     *
     * @return count of processed messages
     */
    public int getProcessedMessageCount() {
        return processedMessageCount.get();
    }
    
    /**
     * Get the number of failed message processing attempts.
     *
     * @return count of failed messages
     */
    public int getFailedMessageCount() {
        return failedMessageCount.get();
    }
}