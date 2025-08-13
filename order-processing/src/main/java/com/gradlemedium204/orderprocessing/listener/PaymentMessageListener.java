package com.gradlemedium204.orderprocessing.listener;

import com.gradlemedium204.orderprocessing.service.PaymentService;
import com.gradlemedium204.awsintegration.service.SqsService;
import com.gradlemedium204.awsintegration.model.SqsMessage;
import com.gradlemedium204.orderprocessing.constants.OrderProcessingConstants;
import com.gradlemedium204.orderprocessing.exception.PaymentException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SQS message listener for processing payment confirmation messages.
 * This listener polls the payment processing queue at regular intervals,
 * processes incoming payment confirmation messages, and handles payment success/failure scenarios.
 */
@Component
public class PaymentMessageListener {

    private static final Logger logger = LoggerFactory.getLogger(PaymentMessageListener.class);
    private static final int MAX_PROCESSING_ATTEMPTS = 3;
    
    /**
     * Payment service for processing payment confirmations and handling payment failures.
     */
    private final PaymentService paymentService;
    
    /**
     * SQS service for message handling and queue operations.
     */
    private final SqsService sqsService;
    
    /**
     * Counter for tracking processed messages.
     */
    private final AtomicInteger processedMessageCount = new AtomicInteger(0);

    /**
     * Constructs a new PaymentMessageListener with the specified services.
     *
     * @param paymentService payment service for processing confirmations
     * @param sqsService SQS service for message handling
     */
    @Autowired
    public PaymentMessageListener(PaymentService paymentService, SqsService sqsService) {
        this.paymentService = paymentService;
        this.sqsService = sqsService;
    }

    /**
     * Scheduled method that polls the payment processing queue for messages.
     * Processes any received messages and deletes them from the queue after successful processing.
     */
    @Scheduled(fixedDelay = 5000) // Poll every 5 seconds
    public void pollPaymentMessages() {
        String queueUrl;
        
        try {
            queueUrl = sqsService.getQueueUrl(OrderProcessingConstants.PAYMENT_PROCESSING_QUEUE);
        } catch (Exception e) {
            logger.error("Failed to get queue URL for payment processing: {}", e.getMessage());
            return;
        }
        
        try {
            List<SqsMessage> messages = sqsService.receiveMessages(queueUrl);
            
            if (messages.isEmpty()) {
                logger.debug("No payment messages available for processing");
                return;
            }
            
            logger.info("Received {} payment messages for processing", messages.size());
            
            for (SqsMessage message : messages) {
                try {
                    // Process the payment message
                    boolean processed = handlePaymentMessage(message.getBody());
                    
                    if (processed) {
                        // Delete the message from the queue if processed successfully
                        sqsService.deleteMessage(queueUrl, message.getReceiptHandle());
                        processedMessageCount.incrementAndGet();
                        logger.debug("Deleted processed payment message from queue");
                    } else {
                        logger.warn("Failed to process payment message, leaving in queue for retry");
                        // Message will be visible again after visibility timeout expires
                    }
                } catch (Exception e) {
                    logger.error("Error processing payment message: {}", e.getMessage(), e);
                    // Message will be visible again after visibility timeout expires
                    
                    // Check if the message has been attempted too many times
                    // In a production system, we might implement a dead letter queue
                    // FIXME: Implement dead letter queue for failed messages
                }
            }
            
        } catch (Exception e) {
            logger.error("Error polling payment processing queue: {}", e.getMessage(), e);
        }
    }

    /**
     * Handles incoming payment messages by parsing the JSON content and 
     * determining if it's a payment confirmation or failure notification.
     *
     * @param message the JSON message string from SQS
     * @return true if message processing was successful, false otherwise
     */
    public boolean handlePaymentMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            logger.warn("Received empty payment message");
            return false;
        }
        
        logger.info("Processing payment message: {}", message);
        
        try {
            JSONObject paymentData = new JSONObject(message);
            
            String paymentReference = paymentData.optString("paymentReference");
            if (paymentReference == null || paymentReference.trim().isEmpty()) {
                logger.error("Payment message missing required payment reference");
                return false;
            }
            
            String status = paymentData.optString("status");
            
            if ("COMPLETED".equals(status)) {
                processPaymentConfirmation(paymentReference);
                return true;
            } else if ("FAILED".equals(status)) {
                String errorMessage = paymentData.optString("errorMessage", "Unknown payment failure");
                processPaymentFailure(paymentReference, errorMessage);
                return true;
            } else {
                logger.warn("Unknown payment status: {}", status);
                return false;
            }
            
        } catch (JSONException e) {
            logger.error("Failed to parse payment message JSON: {}", e.getMessage(), e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error processing payment message: {}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * Processes a successful payment confirmation by updating order status
     * and triggering the next steps in the order fulfillment workflow.
     *
     * @param paymentReference unique payment reference identifier
     */
    public void processPaymentConfirmation(String paymentReference) {
        logger.info("Processing payment confirmation for reference: {}", paymentReference);
        
        try {
            // In a full implementation, this would update order status and trigger fulfillment
            // For now, we'll just validate the payment is complete
            
            if (paymentReference == null || paymentReference.trim().isEmpty()) {
                throw new IllegalArgumentException("Payment reference cannot be empty");
            }
            
            // Check if the payment status is actually COMPLETED
            if (paymentService.getPaymentStatus(paymentReference) != 
                    com.gradlemedium204.orderprocessing.enums.PaymentStatus.COMPLETED) {
                
                logger.warn("Payment reference {} is not in COMPLETED status", paymentReference);
                throw new PaymentException("Payment is not in COMPLETED status: " + paymentReference);
            }
            
            // TODO: Implement integration with order service to update order status
            // TODO: Trigger inventory reservation confirmation
            // TODO: Trigger shipping process initialization
            
            logger.info("Successfully processed payment confirmation for reference: {}", paymentReference);
            
        } catch (PaymentException e) {
            logger.error("Payment service error when processing confirmation: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error processing payment confirmation: {}", e.getMessage(), e);
            throw new PaymentException("Failed to process payment confirmation: " + e.getMessage(), e);
        }
    }

    /**
     * Processes a payment failure by updating the order status, potentially 
     * retrying the payment, or cancelling the order based on business rules.
     *
     * @param paymentReference unique payment reference identifier
     * @param errorMessage error message describing the payment failure
     */
    public void processPaymentFailure(String paymentReference, String errorMessage) {
        logger.info("Processing payment failure for reference: {}, error: {}", 
                paymentReference, errorMessage);
        
        try {
            if (paymentReference == null || paymentReference.trim().isEmpty()) {
                throw new IllegalArgumentException("Payment reference cannot be empty");
            }
            
            // Check if the payment status is actually FAILED
            if (paymentService.getPaymentStatus(paymentReference) != 
                    com.gradlemedium204.orderprocessing.enums.PaymentStatus.FAILED) {
                
                logger.warn("Payment reference {} is not in FAILED status", paymentReference);
                throw new PaymentException("Payment is not in FAILED status: " + paymentReference);
            }
            
            // TODO: Implement retry logic for failed payments based on error type
            // TODO: Update order status to reflect payment failure
            // TODO: Send notification to customer about payment failure
            
            // Example of how we might determine if payment should be retried
            boolean shouldRetryPayment = isRetryableError(errorMessage);
            if (shouldRetryPayment) {
                logger.info("Scheduling payment retry for reference: {}", paymentReference);
                // Implementation would be added here for retry logic
            } else {
                logger.info("Payment failure is not retryable, marking order for cancellation: {}", paymentReference);
                // Implementation would be added here for order cancellation
            }
            
            logger.info("Successfully processed payment failure for reference: {}", paymentReference);
            
        } catch (PaymentException e) {
            logger.error("Payment service error when processing failure: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error processing payment failure: {}", e.getMessage(), e);
            throw new PaymentException("Failed to process payment failure: " + e.getMessage(), e);
        }
    }
    
    /**
     * Determines if a payment error is retryable based on the error message.
     * Some payment failures (temporary network issues, gateway timeouts) can be retried,
     * while others (invalid card, insufficient funds) should not be retried.
     *
     * @param errorMessage the error message from the payment gateway
     * @return true if the error is retryable, false otherwise
     */
    private boolean isRetryableError(String errorMessage) {
        if (errorMessage == null) {
            return false;
        }
        
        String lowerCaseError = errorMessage.toLowerCase();
        
        // These are examples of errors that might be retryable
        return lowerCaseError.contains("timeout") || 
               lowerCaseError.contains("network") ||
               lowerCaseError.contains("connection") ||
               lowerCaseError.contains("temporary") ||
               lowerCaseError.contains("retry");
        
        // FIXME: Implement more comprehensive logic for determining retryable errors
        // based on specific payment gateway error codes
    }
    
    /**
     * Returns the number of successfully processed messages since application start.
     *
     * @return count of processed messages
     */
    public int getProcessedMessageCount() {
        return processedMessageCount.get();
    }
}