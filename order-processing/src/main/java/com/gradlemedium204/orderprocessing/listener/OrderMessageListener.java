package com.gradlemedium204.orderprocessing.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gradlemedium204.awsintegration.model.SqsMessage;
import com.gradlemedium204.awsintegration.service.SqsService;
import com.gradlemedium204.orderprocessing.constants.OrderProcessingConstants;
import com.gradlemedium204.orderprocessing.exception.OrderProcessingException;
import com.gradlemedium204.orderprocessing.service.OrderWorkflowService;

import java.util.List;

/**
 * SQS message listener for processing asynchronous order processing messages.
 * This component is responsible for polling the order processing queue
 * and handling various order-related events like creation and updates.
 */
@Component
public class OrderMessageListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderMessageListener.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    private final OrderWorkflowService orderWorkflowService;
    private final SqsService sqsService;
    
    @Value("${aws.sqs.endpoint}")
    private String sqsEndpoint;
    
    @Value("${aws.region}")
    private String awsRegion;
    
    /**
     * Constructor for OrderMessageListener.
     * 
     * @param orderWorkflowService Order workflow service for processing
     * @param sqsService SQS service for message handling
     */
    @Autowired
    public OrderMessageListener(OrderWorkflowService orderWorkflowService, SqsService sqsService) {
        this.orderWorkflowService = orderWorkflowService;
        this.sqsService = sqsService;
    }
    
    /**
     * Scheduled method to poll the order processing queue and process messages.
     * This method runs on a fixed schedule to retrieve and process messages.
     * 
     * @throws OrderProcessingException if there's an error processing messages
     */
    @Scheduled(fixedDelayString = "${aws.sqs.polling.interval:5000}")
    public void pollOrderQueue() {
        try {
            logger.debug("Polling order processing queue for messages");
            
            // Get queue URL from queue name
            String queueUrl = getQueueUrl(OrderProcessingConstants.ORDER_PROCESSING_QUEUE);
            
            // Receive messages from the queue
            List<SqsMessage> messages = sqsService.receiveMessages(queueUrl);
            
            if (!messages.isEmpty()) {
                logger.info("Received {} messages from order processing queue", messages.size());
                
                for (SqsMessage message : messages) {
                    try {
                        // Process the message
                        handleOrderMessage(message.getBody());
                        
                        // Delete the message after successful processing
                        sqsService.deleteMessage(queueUrl, message.getReceiptHandle());
                    } catch (Exception e) {
                        logger.error("Error processing message: {}", message.getMessageId(), e);
                        // FIXME: Implement dead letter queue handling for failed messages
                        // For now, we don't delete the message so it can be retried
                    }
                }
            } else {
                logger.debug("No messages in order processing queue");
            }
        } catch (Exception e) {
            logger.error("Error polling order processing queue", e);
            throw new OrderProcessingException("Failed to poll order processing queue", e);
        }
    }
    
    /**
     * Handles incoming order processing messages by parsing the JSON content
     * and dispatching to appropriate processing methods based on the message type.
     * 
     * @param message JSON message content to process
     * @throws OrderProcessingException if message parsing or handling fails
     */
    public void handleOrderMessage(String message) {
        try {
            logger.info("Handling order message: {}", message);
            
            // Parse the message
            JsonNode messageNode = objectMapper.readTree(message);
            
            // Determine message type and process accordingly
            String messageType = messageNode.path("type").asText();
            
            switch (messageType) {
                case "ORDER_CREATED":
                    Long orderId = messageNode.path("orderId").asLong();
                    processOrderCreated(orderId);
                    break;
                    
                case "ORDER_UPDATED":
                    Long updatedOrderId = messageNode.path("orderId").asLong();
                    String status = messageNode.path("status").asText();
                    processOrderUpdated(updatedOrderId, status);
                    break;
                    
                case "ORDER_WORKFLOW_EXECUTE":
                    Long workflowOrderId = messageNode.path("orderId").asLong();
                    executeOrderWorkflow(workflowOrderId);
                    break;
                    
                default:
                    logger.warn("Unknown message type: {}", messageType);
                    // TODO: Implement handling for additional message types
                    break;
            }
        } catch (JsonProcessingException e) {
            logger.error("Error parsing message JSON", e);
            throw new OrderProcessingException("Failed to parse message JSON", e);
        } catch (Exception e) {
            logger.error("Error processing order message", e);
            throw new OrderProcessingException("Failed to process order message", e);
        }
    }
    
    /**
     * Processes order created event by triggering the order workflow.
     * 
     * @param orderId ID of the created order
     */
    public void processOrderCreated(Long orderId) {
        if (orderId == null) {
            logger.error("Received null orderId for ORDER_CREATED event");
            return;
        }
        
        logger.info("Processing ORDER_CREATED event for orderId: {}", orderId);
        
        try {
            // Execute the full order workflow for new orders
            orderWorkflowService.executeOrderWorkflow(orderId);
        } catch (Exception e) {
            logger.error("Error processing order creation for orderId: {}", orderId, e);
            throw new OrderProcessingException("Failed to process order creation", e);
        }
    }
    
    /**
     * Processes order updated event by handling status changes.
     * 
     * @param orderId ID of the updated order
     * @param status New status of the order
     */
    public void processOrderUpdated(Long orderId, String status) {
        if (orderId == null) {
            logger.error("Received null orderId for ORDER_UPDATED event");
            return;
        }
        
        if (status == null || status.isEmpty()) {
            logger.error("Received null or empty status for ORDER_UPDATED event");
            return;
        }
        
        logger.info("Processing ORDER_UPDATED event for orderId: {}, status: {}", orderId, status);
        
        try {
            // Handle based on the new status
            switch (status.toUpperCase()) {
                case "PAYMENT_REQUIRED":
                    // Process payment for the order
                    orderWorkflowService.processPaymentStep(orderId);
                    break;
                    
                case "INVENTORY_REQUIRED":
                    // Reserve inventory for the order
                    orderWorkflowService.processInventoryStep(orderId);
                    break;
                    
                case "SHIPMENT_REQUIRED":
                    // Create shipment for the order
                    orderWorkflowService.processShipmentStep(orderId);
                    break;
                    
                case "CANCELLED":
                    // Handle order cancellation
                    // TODO: Implement cancellation handling with proper rollback of resources
                    logger.warn("Order cancellation handling not fully implemented for orderId: {}", orderId);
                    break;
                    
                default:
                    logger.info("No specific handling for status update to '{}' for orderId: {}", status, orderId);
                    break;
            }
        } catch (Exception e) {
            logger.error("Error processing order update for orderId: {}, status: {}", orderId, status, e);
            throw new OrderProcessingException("Failed to process order update", e);
        }
    }
    
    /**
     * Helper method to execute the complete order workflow.
     * 
     * @param orderId ID of the order to process
     */
    private void executeOrderWorkflow(Long orderId) {
        if (orderId == null) {
            logger.error("Received null orderId for ORDER_WORKFLOW_EXECUTE event");
            return;
        }
        
        logger.info("Executing complete order workflow for orderId: {}", orderId);
        
        try {
            orderWorkflowService.executeOrderWorkflow(orderId);
        } catch (Exception e) {
            logger.error("Error executing order workflow for orderId: {}", orderId, e);
            throw new OrderProcessingException("Failed to execute order workflow", e);
        }
    }
    
    /**
     * Helper method to construct the queue URL from queue name.
     * 
     * @param queueName The name of the queue
     * @return The full queue URL
     */
    private String getQueueUrl(String queueName) {
        try {
            return sqsService.getQueueUrl(queueName);
        } catch (Exception e) {
            // Fallback to constructing URL if getQueueUrl fails
            logger.warn("Failed to get queue URL using service, constructing URL manually", e);
            return String.format("%s/%s/%s", sqsEndpoint, awsRegion, queueName);
        }
    }
}