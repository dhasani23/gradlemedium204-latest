package com.gradlemedium204.orderprocessing.service;

import com.gradlemedium204.awsintegration.service.SnsService;
import com.gradlemedium204.orderprocessing.dto.OrderDto;
import com.gradlemedium204.orderprocessing.entity.Order;
import com.gradlemedium204.orderprocessing.entity.Shipment;
import com.gradlemedium204.orderprocessing.enums.OrderStatus;
import com.gradlemedium204.orderprocessing.mapper.OrderMapper;
import com.gradlemedium204.orderprocessing.repository.OrderRepository;
import com.gradlemedium204.orderprocessing.repository.ShipmentRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service class providing order tracking capabilities and status update notifications.
 * This class manages tracking order status, maintaining order history,
 * and sending notifications when order status changes.
 */
@Service
public class OrderTrackingService {

    private static final Logger logger = LoggerFactory.getLogger(OrderTrackingService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OrderRepository orderRepository;
    private final ShipmentRepository shipmentRepository;
    private final SnsService snsService;

    @Value("${aws.sns.orderStatus.topic:order-status-topic}")
    private String orderStatusTopic;

    /**
     * Constructor for OrderTrackingService.
     *
     * @param orderRepository Repository for order data access
     * @param shipmentRepository Repository for shipment data access
     * @param snsService SNS service for notifications
     */
    @Autowired
    public OrderTrackingService(
            OrderRepository orderRepository,
            ShipmentRepository shipmentRepository,
            SnsService snsService) {
        this.orderRepository = orderRepository;
        this.shipmentRepository = shipmentRepository;
        this.snsService = snsService;
        logger.info("OrderTrackingService initialized");
    }

    /**
     * Tracks an order by order number.
     *
     * @param orderNumber The order number to track
     * @return OrderDto containing order details, or null if not found
     */
    @Transactional(readOnly = true)
    public OrderDto trackOrder(String orderNumber) {
        logger.debug("Tracking order with order number: {}", orderNumber);
        
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            logger.warn("Attempted to track order with null or empty order number");
            return null;
        }
        
        try {
            Order order = orderRepository.findByOrderNumber(orderNumber);
            if (order == null) {
                logger.info("Order not found for order number: {}", orderNumber);
                return null;
            }
            
            // Create a simple OrderDto
            OrderDto orderDto = new OrderDto();
            orderDto.setId(order.getId());
            orderDto.setOrderNumber(order.getOrderNumber());
            orderDto.setStatus(order.getStatus());
            
            // Enrich with shipment data if available
            enrichWithShipmentData(orderDto, order.getId());
            
            logger.debug("Successfully retrieved order: {}", orderDto);
            return orderDto;
        } catch (Exception e) {
            logger.error("Error tracking order with order number: {}", orderNumber, e);
            return null;
        }
    }

    /**
     * Updates the status of an order.
     *
     * @param orderId The ID of the order to update
     * @param status The new order status
     * @throws IllegalArgumentException if order is not found or status transition is invalid
     */
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        logger.debug("Updating order status for order ID: {} to {}", orderId, status);
        
        if (orderId == null || status == null) {
            logger.warn("Null orderId or status provided");
            throw new IllegalArgumentException("Order ID and status must not be null");
        }
        
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        if (!orderOptional.isPresent()) {
            logger.warn("Order not found for ID: {}", orderId);
            throw new IllegalArgumentException("Order not found with ID: " + orderId);
        }
        
        Order order = orderOptional.get();
        OrderStatus currentStatus = order.getStatus();
        
        // Check if the status transition is valid
        if (currentStatus != null && !currentStatus.canTransitionTo(status)) {
            logger.warn("Invalid status transition from {} to {} for order ID: {}", 
                    currentStatus, status, orderId);
            throw new IllegalArgumentException(
                    "Invalid status transition from " + currentStatus + " to " + status);
        }
        
        // Update the status and save
        OrderStatus previousStatus = order.getStatus();
        order.setStatus(status);
        
        orderRepository.save(order);
        logger.info("Order status updated for order ID: {} from {} to {}", 
                orderId, previousStatus, status);
        
        // Send notification about status change
        notifyOrderStatusChange(orderId, status);
    }

    /**
     * Retrieves the timeline of status changes for an order.
     *
     * @param orderId The ID of the order
     * @return List of status change entries, or empty list if not found
     */
    @Transactional(readOnly = true)
    public List<String> getOrderTimeline(Long orderId) {
        logger.debug("Retrieving order timeline for order ID: {}", orderId);
        
        if (orderId == null) {
            logger.warn("Null orderId provided");
            return Collections.emptyList();
        }
        
        // For now, return an empty list since we don't have the status history
        return new ArrayList<>();
    }

    /**
     * Sends a notification when an order's status changes.
     *
     * @param orderId The ID of the order
     * @param newStatus The new order status
     */
    public void notifyOrderStatusChange(Long orderId, OrderStatus newStatus) {
        logger.debug("Sending notification for order status change. Order ID: {}, New Status: {}", 
                orderId, newStatus);
        
        try {
            Optional<Order> orderOptional = orderRepository.findById(orderId);
            if (!orderOptional.isPresent()) {
                logger.warn("Cannot send notification - Order not found for ID: {}", orderId);
                return;
            }
            
            Order order = orderOptional.get();
            
            // Build message content
            String message = String.format(
                    "Order %s (ID: %d) status has changed to %s",
                    order.getOrderNumber(), orderId, newStatus);
            
            // Send notification
            snsService.publish(orderStatusTopic, message);
            logger.info("Order status change notification sent for order ID: {}", orderId);
        } catch (Exception e) {
            // Non-blocking - log error but don't fail the operation
            logger.error("Failed to send order status notification for order ID: {}", orderId, e);
        }
    }

    /**
     * Enriches order DTO with shipment tracking information.
     * 
     * @param orderDto The order DTO to enrich
     * @param orderId The order ID to find shipment for
     */
    private void enrichWithShipmentData(OrderDto orderDto, Long orderId) {
        if (orderDto == null || orderId == null) {
            return;
        }
        
        Optional<Shipment> shipmentOptional = shipmentRepository.findByOrderId(orderId);
        if (shipmentOptional.isPresent()) {
            Shipment shipment = shipmentOptional.get();
            // TODO: Create and use a proper ShipmentMapper
            orderDto.setShippingCarrier(shipment.getCarrier());
            orderDto.setTrackingNumber(shipment.getTrackingNumber());
            orderDto.setEstimatedDeliveryDate(shipment.getEstimatedDeliveryDate());
        }
    }
    
    /**
     * Validates if an order exists.
     * 
     * @param orderId The order ID to check
     * @return true if order exists, false otherwise
     */
    public boolean orderExists(Long orderId) {
        if (orderId == null) {
            return false;
        }
        return orderRepository.existsById(orderId);
    }
    
    /**
     * Gets order status.
     * 
     * @param orderId The order ID
     * @return OrderStatus or null if order not found
     */
    @Transactional(readOnly = true)
    public OrderStatus getOrderStatus(Long orderId) {
        if (orderId == null) {
            return null;
        }
        
        Optional<Order> orderOptional = orderRepository.findById(orderId);
        return orderOptional.map(Order::getStatus).orElse(null);
    }
}