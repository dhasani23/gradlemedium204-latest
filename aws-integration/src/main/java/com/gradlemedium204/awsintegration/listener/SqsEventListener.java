package com.gradlemedium204.awsintegration.listener;

import com.gradlemedium204.awsintegration.exception.SqsException;
import com.gradlemedium204.awsintegration.handler.SqsMessageHandler;
import com.gradlemedium204.awsintegration.model.SqsMessage;
import com.gradlemedium204.awsintegration.service.SqsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Event listener for SQS message consumption and processing.
 * This class is responsible for polling SQS queues and forwarding messages
 * to the appropriate handler for processing.
 */
@Component
public class SqsEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqsEventListener.class);
    
    /**
     * Default polling interval in milliseconds
     */
    private static final long DEFAULT_POLLING_INTERVAL_MS = 1000;
    
    /**
     * Maximum polling interval in milliseconds
     */
    private static final long MAX_POLLING_INTERVAL_MS = 20000;
    
    /**
     * Polling thread pool size
     */
    private static final int POLLING_THREAD_POOL_SIZE = 2;
    
    /**
     * Handler for processing SQS messages
     */
    private final SqsMessageHandler messageHandler;
    
    /**
     * SQS service for message operations
     */
    private final SqsService sqsService;
    
    /**
     * Thread pool for polling SQS queues
     */
    private ExecutorService pollingExecutor;
    
    /**
     * Flag to control the polling loop
     */
    private final AtomicBoolean isRunning = new AtomicBoolean(false);
    
    /**
     * Currently active queue URL
     */
    private String activeQueueUrl;
    
    /**
     * Current polling interval in milliseconds
     */
    private long pollingIntervalMs = DEFAULT_POLLING_INTERVAL_MS;

    /**
     * Creates a new SQS event listener with the specified message handler.
     *
     * @param messageHandler handler for processing SQS messages
     * @param sqsService SQS service for queue operations
     */
    @Autowired
    public SqsEventListener(SqsMessageHandler messageHandler, SqsService sqsService) {
        this.messageHandler = messageHandler;
        this.sqsService = sqsService;
    }

    /**
     * Handle SQS message event by delegating to the message handler.
     *
     * @param message the SQS message to handle
     */
    public void onSqsMessage(SqsMessage message) {
        try {
            LOGGER.debug("Received SQS message: {}", message.getMessageId());
            messageHandler.handleMessage(message);
        } catch (Exception e) {
            LOGGER.error("Error handling SQS message: {}", e.getMessage(), e);
            // Not rethrowing - let the polling continue for other messages
        }
    }

    /**
     * Start listening to SQS queue with the specified URL.
     * This method initiates a background polling process that continuously 
     * checks for new messages and processes them.
     *
     * @param queueUrl the URL of the SQS queue to listen to
     * @throws IllegalStateException if the listener is already running
     * @throws IllegalArgumentException if the queueUrl is null or empty
     */
    public void startListening(String queueUrl) {
        if (queueUrl == null || queueUrl.isEmpty()) {
            throw new IllegalArgumentException("Queue URL cannot be null or empty");
        }
        
        if (isRunning.get()) {
            LOGGER.warn("SQS listener is already running. Stop it first before starting a new one.");
            throw new IllegalStateException("SQS listener is already running");
        }
        
        LOGGER.info("Starting SQS listener for queue: {}", queueUrl);
        
        this.activeQueueUrl = queueUrl;
        this.isRunning.set(true);
        
        // Initialize the thread pool
        this.pollingExecutor = Executors.newFixedThreadPool(POLLING_THREAD_POOL_SIZE);
        
        // Submit the polling task
        pollingExecutor.submit(this::pollQueue);
        
        LOGGER.info("SQS listener started successfully");
    }

    /**
     * Stop listening to the active SQS queue.
     * This method stops the background polling process.
     * 
     * @throws IllegalStateException if the listener is not running
     */
    public void stopListening() {
        if (!isRunning.get()) {
            LOGGER.warn("SQS listener is not running. Nothing to stop.");
            throw new IllegalStateException("SQS listener is not running");
        }
        
        LOGGER.info("Stopping SQS listener...");
        
        // Signal the polling task to stop
        this.isRunning.set(false);
        
        // Shutdown the executor service
        if (pollingExecutor != null) {
            try {
                // Initiate an orderly shutdown
                pollingExecutor.shutdown();
                
                // Wait a while for existing tasks to terminate
                if (!pollingExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                    // Force shutdown if still running
                    pollingExecutor.shutdownNow();
                    
                    // Wait a while for tasks to respond to being cancelled
                    if (!pollingExecutor.awaitTermination(60, TimeUnit.SECONDS)) {
                        LOGGER.error("Polling executor did not terminate");
                    }
                }
            } catch (InterruptedException ie) {
                // (Re-)Cancel if current thread also interrupted
                pollingExecutor.shutdownNow();
                // Preserve interrupt status
                Thread.currentThread().interrupt();
            }
        }
        
        this.activeQueueUrl = null;
        LOGGER.info("SQS listener stopped successfully");
    }
    
    /**
     * Poll the SQS queue for messages and process them.
     * This method runs in a loop until stopped.
     */
    private void pollQueue() {
        // Keep track of empty polls to implement exponential backoff
        int consecutiveEmptyPolls = 0;
        
        while (isRunning.get()) {
            try {
                // Check if queue is active
                if (activeQueueUrl == null || activeQueueUrl.isEmpty()) {
                    LOGGER.warn("No active queue URL set");
                    sleepForInterval();
                    continue;
                }
                
                // Poll for messages
                List<SqsMessage> messages = sqsService.receiveMessages(activeQueueUrl);
                
                if (messages.isEmpty()) {
                    // No messages found, apply backoff strategy
                    consecutiveEmptyPolls++;
                    applyBackoffStrategy(consecutiveEmptyPolls);
                } else {
                    // Process each message
                    for (SqsMessage message : messages) {
                        // Process the message if listener is still running
                        if (isRunning.get()) {
                            onSqsMessage(message);
                        } else {
                            LOGGER.info("Listener stopped, skipping message processing");
                            break;
                        }
                    }
                    
                    // Reset backoff after successful message retrieval
                    consecutiveEmptyPolls = 0;
                    pollingIntervalMs = DEFAULT_POLLING_INTERVAL_MS;
                }
                
            } catch (SqsException e) {
                LOGGER.error("Error polling SQS queue: {}", e.getMessage(), e);
                
                // Apply backoff on error
                consecutiveEmptyPolls++;
                applyBackoffStrategy(consecutiveEmptyPolls);
            } catch (Exception e) {
                LOGGER.error("Unexpected error during SQS polling: {}", e.getMessage(), e);
                
                // Apply backoff on error
                consecutiveEmptyPolls++;
                applyBackoffStrategy(consecutiveEmptyPolls);
            }
            
            // Sleep for the polling interval
            sleepForInterval();
        }
        
        LOGGER.info("SQS polling loop terminated");
    }
    
    /**
     * Apply backoff strategy based on consecutive empty polls.
     * This increases the polling interval to reduce API calls when the queue is empty.
     * 
     * @param consecutiveEmptyPolls number of consecutive polls that returned no messages
     */
    private void applyBackoffStrategy(int consecutiveEmptyPolls) {
        // Simple exponential backoff with upper limit
        if (consecutiveEmptyPolls > 0) {
            // Double the polling interval for each empty poll, up to the max
            pollingIntervalMs = Math.min(
                DEFAULT_POLLING_INTERVAL_MS * (long)Math.pow(2, consecutiveEmptyPolls - 1),
                MAX_POLLING_INTERVAL_MS
            );
            LOGGER.debug("Applied backoff strategy. New polling interval: {} ms", pollingIntervalMs);
        }
    }
    
    /**
     * Sleep for the current polling interval.
     */
    private void sleepForInterval() {
        try {
            Thread.sleep(pollingIntervalMs);
        } catch (InterruptedException e) {
            LOGGER.debug("Polling sleep interrupted");
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Check if the listener is currently running.
     * 
     * @return true if the listener is running, false otherwise
     */
    public boolean isRunning() {
        return isRunning.get();
    }
    
    /**
     * Get the URL of the currently active queue.
     * 
     * @return the active queue URL or null if no queue is active
     */
    public String getActiveQueueUrl() {
        return activeQueueUrl;
    }
    
    /**
     * Set the polling interval for the SQS listener.
     * This allows customizing how often the listener checks for new messages.
     * 
     * @param intervalMs polling interval in milliseconds
     * @throws IllegalArgumentException if intervalMs is negative or zero
     */
    public void setPollingInterval(long intervalMs) {
        if (intervalMs <= 0) {
            throw new IllegalArgumentException("Polling interval must be positive");
        }
        this.pollingIntervalMs = Math.min(intervalMs, MAX_POLLING_INTERVAL_MS);
        LOGGER.debug("Polling interval set to {} ms", this.pollingIntervalMs);
    }
    
    // TODO: Add support for multiple queue listeners
    
    // TODO: Implement metrics collection for monitoring message processing rates
    
    // FIXME: Add proper error handling for specific queue states (deleted, access denied, etc.)
}