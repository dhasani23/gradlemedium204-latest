package com.gradlemedium204.awsintegration.service;

import com.gradlemedium204.awsintegration.model.SqsMessage;

import java.util.List;
import java.util.Map;

/**
 * Interface defining contract for queue-based message operations.
 * 
 * This interface provides the abstraction for queue service implementations such as AWS SQS.
 * It defines the standard operations for sending, receiving, and managing messages
 * within a distributed queue system.
 */
public interface MessageQueue {
    
    /**
     * Sends a message to the specified queue.
     * 
     * @param queueUrl    The URL of the queue where message should be sent
     * @param messageBody The content of the message to be sent
     * @return The message ID if the send operation was successful
     * @throws com.gradlemedium204.awsintegration.exception.SqsException if the operation fails
     */
    String sendMessage(String queueUrl, String messageBody);
    
    /**
     * Receives messages from the specified queue.
     * Implementation may limit the maximum number of messages retrieved or apply
     * other constraints based on configuration.
     * 
     * @param queueUrl The URL of the queue from which to receive messages
     * @return A list of SqsMessage objects representing the received messages
     *         (may be empty if no messages are available)
     * @throws com.gradlemedium204.awsintegration.exception.SqsException if the operation fails
     */
    List<SqsMessage> receiveMessages(String queueUrl);
    
    /**
     * Deletes a message from the specified queue using its receipt handle.
     * This confirms that the message was processed successfully and should not be
     * processed again.
     * 
     * @param queueUrl      The URL of the queue from which the message should be deleted
     * @param receiptHandle The receipt handle of the message to delete
     * @throws com.gradlemedium204.awsintegration.exception.SqsException if the operation fails
     */
    void deleteMessage(String queueUrl, String receiptHandle);
    
    /**
     * Gets the attributes of the specified queue.
     * This can include information like message count, delay seconds, visibility timeout, etc.
     * 
     * @param queueUrl The URL of the queue whose attributes should be retrieved
     * @return A map containing the attribute names and values
     * @throws com.gradlemedium204.awsintegration.exception.SqsException if the operation fails
     */
    Map<String, String> getQueueAttributes(String queueUrl);
    
    // TODO: Consider adding methods for batch operations to improve performance
    
    // FIXME: Add parameter validation for all methods to prevent runtime errors
}