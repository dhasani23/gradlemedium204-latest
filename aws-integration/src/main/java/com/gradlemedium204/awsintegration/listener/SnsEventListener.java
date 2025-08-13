package com.gradlemedium204.awsintegration.listener;

import com.gradlemedium204.awsintegration.handler.SnsMessageHandler;
import com.gradlemedium204.awsintegration.model.SnsMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Event listener for SNS notifications and message processing.
 * This class receives SNS notifications and messages from AWS SNS topics
 * and delegates processing to the appropriate handlers.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Component
public class SnsEventListener {

    private static final Logger logger = LoggerFactory.getLogger(SnsEventListener.class);
    
    private final SnsMessageHandler messageHandler;
    private final ConcurrentLinkedQueue<String> notificationQueue;
    private final ConcurrentLinkedQueue<SnsMessage> messageQueue;
    private final ExecutorService executorService;
    private final int processingThreads = 2;
    private boolean isRunning = false;
    
    /**
     * Constructor for SnsEventListener.
     * 
     * @param messageHandler Handler for processing SNS messages
     */
    @Autowired
    public SnsEventListener(SnsMessageHandler messageHandler) {
        this.messageHandler = messageHandler;
        this.notificationQueue = new ConcurrentLinkedQueue<>();
        this.messageQueue = new ConcurrentLinkedQueue<>();
        this.executorService = Executors.newFixedThreadPool(processingThreads);
        logger.info("SnsEventListener initialized with {} processing threads", processingThreads);
    }
    
    /**
     * Handle SNS notification event.
     * This method receives raw SNS notification content and delegates it to the message handler.
     * It can also optionally queue notifications for asynchronous processing.
     * 
     * @param notification The SNS notification as a string
     */
    public void onSnsNotification(String notification) {
        if (notification == null || notification.trim().isEmpty()) {
            logger.warn("Received null or empty SNS notification. Ignoring.");
            return;
        }
        
        logger.debug("Received SNS notification, size: {} bytes", notification.length());
        
        try {
            // Option 1: Direct processing
            messageHandler.handleNotification(notification);
            
            // Option 2: Queue for asynchronous processing
            // notificationQueue.add(notification);
            // processQueuedNotificationsAsync();
            
            logger.debug("SNS notification processed successfully");
        } catch (Exception e) {
            logger.error("Error processing SNS notification: {}", e.getMessage(), e);
            // FIXME: Implement proper error handling and dead-letter queue
        }
    }
    
    /**
     * Handle SNS message event.
     * This method receives structured SNS messages and delegates them to the message handler.
     * It can also optionally queue messages for asynchronous processing.
     * 
     * @param message The SNS message object
     */
    public void onSnsMessage(SnsMessage message) {
        if (message == null) {
            logger.warn("Received null SNS message. Ignoring.");
            return;
        }
        
        logger.debug("Received SNS message with ID: {}, topic: {}", 
                message.getMessageId(), message.getTopicArn());
        
        try {
            // Option 1: Direct processing
            messageHandler.handleMessage(message);
            
            // Option 2: Queue for asynchronous processing
            // messageQueue.add(message);
            // processQueuedMessagesAsync();
            
            logger.debug("SNS message processed successfully");
        } catch (Exception e) {
            logger.error("Error processing SNS message {}: {}", 
                    message.getMessageId(), e.getMessage(), e);
            // TODO: Consider implementing retry logic for failed messages
        }
    }
    
    /**
     * Start background processing of queued notifications.
     * This method sets up asynchronous processing of notifications in the queue.
     */
    private void processQueuedNotificationsAsync() {
        if (!isRunning) {
            synchronized (this) {
                if (!isRunning) {
                    isRunning = true;
                    executorService.submit(() -> {
                        try {
                            processQueuedNotifications();
                        } finally {
                            isRunning = false;
                        }
                    });
                }
            }
        }
    }
    
    /**
     * Process all queued notifications.
     * This method processes all notifications in the queue sequentially.
     */
    private void processQueuedNotifications() {
        logger.debug("Starting to process queued notifications");
        String notification;
        int processedCount = 0;
        
        while ((notification = notificationQueue.poll()) != null) {
            try {
                messageHandler.handleNotification(notification);
                processedCount++;
                
                // Log progress periodically
                if (processedCount % 10 == 0) {
                    logger.info("Processed {} queued notifications", processedCount);
                }
            } catch (Exception e) {
                logger.error("Error processing queued notification: {}", e.getMessage(), e);
                // TODO: Implement dead-letter queue or error handling mechanism
            }
        }
        
        logger.debug("Finished processing {} queued notifications", processedCount);
    }
    
    /**
     * Start background processing of queued messages.
     * This method sets up asynchronous processing of messages in the queue.
     */
    private void processQueuedMessagesAsync() {
        if (!isRunning) {
            synchronized (this) {
                if (!isRunning) {
                    isRunning = true;
                    executorService.submit(() -> {
                        try {
                            processQueuedMessages();
                        } finally {
                            isRunning = false;
                        }
                    });
                }
            }
        }
    }
    
    /**
     * Process all queued messages.
     * This method processes all messages in the queue sequentially.
     */
    private void processQueuedMessages() {
        logger.debug("Starting to process queued messages");
        SnsMessage message;
        int processedCount = 0;
        
        while ((message = messageQueue.poll()) != null) {
            try {
                messageHandler.handleMessage(message);
                processedCount++;
                
                // Log progress periodically
                if (processedCount % 10 == 0) {
                    logger.info("Processed {} queued messages", processedCount);
                }
            } catch (Exception e) {
                logger.error("Error processing queued message {}: {}", 
                        message.getMessageId(), e.getMessage(), e);
                // TODO: Consider implementing retry mechanism or dead-letter queue
            }
        }
        
        logger.debug("Finished processing {} queued messages", processedCount);
    }
    
    /**
     * Shutdown the listener and its executor service.
     * This method should be called when the application is shutting down.
     */
    public void shutdown() {
        logger.info("Shutting down SnsEventListener");
        executorService.shutdown();
        
        // Process any remaining items in the queue
        processQueuedNotifications();
        processQueuedMessages();
        
        // FIXME: Implement proper graceful shutdown with timeout
        logger.info("SnsEventListener shutdown complete");
    }
    
    /**
     * Get the count of notifications currently in the queue.
     * 
     * @return The number of queued notifications
     */
    public int getQueuedNotificationCount() {
        return notificationQueue.size();
    }
    
    /**
     * Get the count of messages currently in the queue.
     * 
     * @return The number of queued messages
     */
    public int getQueuedMessageCount() {
        return messageQueue.size();
    }
}