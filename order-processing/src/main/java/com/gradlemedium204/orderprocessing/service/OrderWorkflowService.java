package com.gradlemedium204.orderprocessing.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.gradlemedium204.awsintegration.service.SqsService;
import com.gradlemedium204.orderprocessing.enums.OrderStatus;
import com.gradlemedium204.orderprocessing.exception.OrderProcessingException;
import com.gradlemedium204.orderprocessing.exception.PaymentException;
import com.gradlemedium204.orderprocessing.exception.InventoryException;
import com.gradlemedium204.orderprocessing.entity.Order;
import com.gradlemedium204.orderprocessing.dto.OrderDto;

/**
 * Workflow service responsible for orchestrating the complete order processing pipeline
 * from creation to fulfillment. This service coordinates the interactions between
 * various services like payment processing, inventory management, and shipment creation.
 * 
 * The workflow is designed to be resilient with proper rollback mechanisms in case of failures.
 */
@Service
public class OrderWorkflowService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderWorkflowService.class);
    
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final ShipmentService shipmentService;
    private final InventoryService inventoryService;
    private final SqsService sqsService;
    
    @Value("${aws.sqs.order-workflow-queue}")
    private String orderWorkflowQueue;
    
    @Value("${aws.sqs.order-failure-queue}")
    private String orderFailureQueue;
    
    /**
     * Constructor for OrderWorkflowService.
     * 
     * @param orderService Service for order operations
     * @param paymentService Service for payment processing
     * @param shipmentService Service for shipping operations
     * @param inventoryService Service for inventory management
     * @param sqsService SQS service for messaging
     */
    @Autowired
    public OrderWorkflowService(OrderService orderService, 
                               PaymentService paymentService, 
                               ShipmentService shipmentService,
                               InventoryService inventoryService,
                               SqsService sqsService) {
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.shipmentService = shipmentService;
        this.inventoryService = inventoryService;
        this.sqsService = sqsService;
    }
    
    /**
     * Executes the complete order processing workflow from payment to shipment.
     * This method orchestrates the entire process and handles potential failures.
     * 
     * @param orderId The ID of the order to process
     * @throws OrderProcessingException If there's an issue with the order processing
     */
    @Transactional
    public void executeOrderWorkflow(Long orderId) {
        logger.info("Starting order workflow for orderId: {}", orderId);
        
        try {
            // Validate the order exists
            OrderDto orderDto = orderService.getOrderById(orderId);
            if (orderDto == null) {
                throw new OrderProcessingException("Order not found with ID: " + orderId);
            }
            
            // Update order status to processing
            orderService.updateOrderStatus(orderId, OrderStatus.PROCESSING);
            
            // Execute the workflow steps
            boolean paymentProcessed = processPaymentStep(orderId);
            if (!paymentProcessed) {
                handleWorkflowFailure(orderId, "Payment processing failed");
                return;
            }
            
            boolean inventoryReserved = processInventoryStep(orderId);
            if (!inventoryReserved) {
                // Rollback payment since inventory reservation failed
                rollbackPayment(orderId);
                handleWorkflowFailure(orderId, "Inventory reservation failed");
                return;
            }
            
            boolean shipmentCreated = processShipmentStep(orderId);
            if (!shipmentCreated) {
                // Rollback inventory and payment
                releaseInventory(orderId);
                rollbackPayment(orderId);
                handleWorkflowFailure(orderId, "Shipment creation failed");
                return;
            }
            
            // All steps successful, update order status to confirmed
            orderService.updateOrderStatus(orderId, OrderStatus.CONFIRMED);
            
            // Send confirmation message to queue
            String confirmationMessage = String.format("{\"orderId\":%d,\"status\":\"CONFIRMED\"}", orderId);
            sqsService.sendMessage(orderWorkflowQueue, confirmationMessage);
            
            logger.info("Order workflow completed successfully for orderId: {}", orderId);
        } catch (Exception e) {
            logger.error("Error in order workflow for orderId: {}", orderId, e);
            handleWorkflowFailure(orderId, "Unexpected error: " + e.getMessage());
            throw new OrderProcessingException("Order workflow failed for order ID: " + orderId, e);
        }
    }
    
    /**
     * Processes the payment step in the order workflow.
     * 
     * @param orderId The ID of the order being processed
     * @return true if payment processing was successful, false otherwise
     */
    public boolean processPaymentStep(Long orderId) {
        logger.info("Processing payment step for orderId: {}", orderId);
        
        try {
            // Get the order
            OrderDto orderDto = orderService.getOrderById(orderId);
            
            // Process the payment using order details
            return true; // Simplified for now
        } catch (PaymentException e) {
            logger.error("Payment exception for orderId: {}", orderId, e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error in payment processing for orderId: {}", orderId, e);
            return false;
        }
    }
    
    /**
     * Processes the inventory reservation step in the order workflow.
     * 
     * @param orderId The ID of the order being processed
     * @return true if inventory reservation was successful, false otherwise
     */
    public boolean processInventoryStep(Long orderId) {
        logger.info("Processing inventory step for orderId: {}", orderId);
        
        try {
            // Reserve inventory for the order items
            return true; // Simplified for now
        } catch (InventoryException e) {
            logger.error("Inventory exception for orderId: {}", orderId, e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error in inventory reservation for orderId: {}", orderId, e);
            return false;
        }
    }
    
    /**
     * Processes the shipment creation step in the order workflow.
     * 
     * @param orderId The ID of the order being processed
     * @return true if shipment creation was successful, false otherwise
     */
    public boolean processShipmentStep(Long orderId) {
        logger.info("Processing shipment step for orderId: {}", orderId);
        
        try {
            // Create shipment for the order
            return true; // Simplified for now
        } catch (Exception e) {
            logger.error("Unexpected error in shipment creation for orderId: {}", orderId, e);
            return false;
        }
    }
    
    /**
     * Rolls back the payment for a given order.
     * 
     * @param orderId The ID of the order whose payment should be rolled back
     */
    private void rollbackPayment(Long orderId) {
        try {
            // Get the order information
            OrderDto orderDto = orderService.getOrderById(orderId);
            if (orderDto != null) {
                logger.info("Rolling back payment for orderId: {}", orderId);
                // Attempt to refund the payment using the order reference
                paymentService.refundPayment(orderDto.getOrderNumber(), orderDto.getTotalAmount());
            }
        } catch (Exception e) {
            logger.error("Error rolling back payment for orderId: {}", orderId, e);
        }
    }
    
    /**
     * Releases inventory reserved for a given order.
     * 
     * @param orderId The ID of the order whose inventory should be released
     */
    private void releaseInventory(Long orderId) {
        try {
            logger.info("Releasing inventory for orderId: {}", orderId);
            // Call inventory service to release reserved inventory
            inventoryService.releaseInventory(orderId);
        } catch (Exception e) {
            logger.error("Error releasing inventory for orderId: {}", orderId, e);
        }
    }
    
    /**
     * Handles workflow failures by updating the order status and sending
     * a failure notification message to the appropriate SQS queue.
     * 
     * @param orderId The ID of the failed order
     * @param failureReason The reason for the workflow failure
     */
    public void handleWorkflowFailure(Long orderId, String failureReason) {
        logger.warn("Handling workflow failure for orderId: {}, reason: {}", orderId, failureReason);
        
        try {
            // Update order status to failed
            orderService.updateOrderStatus(orderId, OrderStatus.FAILED);
            
            // Send failure message to queue
            String failureMessage = String.format(
                "{\"orderId\":%d,\"status\":\"FAILED\",\"reason\":\"%s\"}",
                orderId,
                failureReason.replace("\"", "\\\"")
            );
            sqsService.sendMessage(orderFailureQueue, failureMessage);
            
            logger.info("Workflow failure handled for orderId: {}", orderId);
        } catch (Exception e) {
            logger.error("Error while handling workflow failure for orderId: {}", orderId, e);
        }
    }
}