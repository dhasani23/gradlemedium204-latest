package com.gradlemedium204.orderprocessing.constants;

/**
 * Constants class containing order processing related constant values and configurations.
 * This class defines fixed values used throughout the order processing module including
 * AWS topic names, queue names, and business rule constants.
 *
 * @since 1.0.0
 */
public final class OrderProcessingConstants {

    /**
     * Private constructor to prevent instantiation.
     */
    private OrderProcessingConstants() {
        // Utility class, do not instantiate
        throw new AssertionError("OrderProcessingConstants should not be instantiated");
    }

    // AWS SNS Topics for various order processing events
    /**
     * SNS topic name for order creation notifications.
     * This topic is used to notify relevant systems when a new order is created.
     */
    public static final String ORDER_CREATED_TOPIC = "order-processing-order-created";

    /**
     * SNS topic name for order update notifications.
     * This topic is used to notify relevant systems when an existing order is updated.
     */
    public static final String ORDER_UPDATED_TOPIC = "order-processing-order-updated";

    /**
     * SNS topic name for payment processing notifications.
     * This topic is used to notify relevant systems when a payment has been processed.
     */
    public static final String PAYMENT_PROCESSED_TOPIC = "order-processing-payment-processed";

    /**
     * SNS topic name for shipment creation notifications.
     * This topic is used to notify relevant systems when a new shipment is created.
     */
    public static final String SHIPMENT_CREATED_TOPIC = "order-processing-shipment-created";

    // AWS SQS Queues for asynchronous message processing
    /**
     * SQS queue name for order processing messages.
     * This queue is used for asynchronous processing of order-related tasks.
     */
    public static final String ORDER_PROCESSING_QUEUE = "order-processing-queue";

    /**
     * SQS queue name for payment processing messages.
     * This queue is used for asynchronous processing of payment-related tasks.
     */
    public static final String PAYMENT_PROCESSING_QUEUE = "payment-processing-queue";

    // Business rules constants
    /**
     * Maximum number of items allowed in a shopping cart.
     * Orders exceeding this limit will require special handling or be rejected.
     */
    public static final int MAX_CART_ITEMS = 50;

    /**
     * Order processing timeout in minutes.
     * If order processing exceeds this duration, the order may be marked for review.
     * 
     * @see com.gradlemedium204.orderprocessing.service.OrderWorkflowService
     */
    public static final int ORDER_TIMEOUT_MINUTES = 30;

    // FIXME: Consider extracting region-specific topic and queue names to configuration properties
    
    // TODO: Add constants for order status transition timeouts
    // TODO: Add constants for order priority levels when implementing priority processing
}