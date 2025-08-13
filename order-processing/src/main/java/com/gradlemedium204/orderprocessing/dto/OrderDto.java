package com.gradlemedium204.orderprocessing.dto;

import com.gradlemedium204.orderprocessing.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for Order information.
 * This class is used to transfer order data between the service layer and clients.
 */
public class OrderDto {
    
    private Long id;
    private String orderNumber;
    private Long userId;
    private String userName;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private String billingAddress;
    private LocalDateTime orderDate;
    private List<OrderItemDto> orderItems;
    private String shippingCarrier;
    private String trackingNumber;
    private LocalDate estimatedDeliveryDate;
    
    /**
     * Default constructor
     */
    public OrderDto() {
        this.orderItems = new ArrayList<>();
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param id Order ID
     * @param orderNumber Order number
     * @param status Order status
     */
    public OrderDto(Long id, String orderNumber, OrderStatus status) {
        this();
        this.id = id;
        this.orderNumber = orderNumber;
        this.status = status;
    }
    
    /**
     * Get the order ID
     * 
     * @return The order ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the order ID
     * 
     * @param id The order ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get the order number
     * 
     * @return The order number
     */
    public String getOrderNumber() {
        return orderNumber;
    }
    
    /**
     * Set the order number
     * 
     * @param orderNumber The order number to set
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    /**
     * Get the user ID
     * 
     * @return The user ID
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Set the user ID
     * 
     * @param userId The user ID to set
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    /**
     * Get the user name
     * 
     * @return The user name
     */
    public String getUserName() {
        return userName;
    }
    
    /**
     * Set the user name
     * 
     * @param userName The user name to set
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    /**
     * Get the order status
     * 
     * @return The order status
     */
    public OrderStatus getStatus() {
        return status;
    }
    
    /**
     * Set the order status
     * 
     * @param status The order status to set
     */
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    
    /**
     * Get the total amount
     * 
     * @return The total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Set the total amount
     * 
     * @param totalAmount The total amount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    /**
     * Get the shipping address
     * 
     * @return The shipping address
     */
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    /**
     * Set the shipping address
     * 
     * @param shippingAddress The shipping address to set
     */
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    /**
     * Get the billing address
     * 
     * @return The billing address
     */
    public String getBillingAddress() {
        return billingAddress;
    }
    
    /**
     * Set the billing address
     * 
     * @param billingAddress The billing address to set
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }
    
    /**
     * Get the order date
     * 
     * @return The order date
     */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    /**
     * Set the order date
     * 
     * @param orderDate The order date to set
     */
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    /**
     * Get the order items
     * 
     * @return The order items
     */
    public List<OrderItemDto> getOrderItems() {
        return orderItems;
    }
    
    /**
     * Set the order items
     * 
     * @param orderItems The order items to set
     */
    public void setOrderItems(List<OrderItemDto> orderItems) {
        this.orderItems = orderItems;
    }
    
    /**
     * Get the shipping carrier
     * 
     * @return The shipping carrier
     */
    public String getShippingCarrier() {
        return shippingCarrier;
    }
    
    /**
     * Set the shipping carrier
     * 
     * @param shippingCarrier The shipping carrier to set
     */
    public void setShippingCarrier(String shippingCarrier) {
        this.shippingCarrier = shippingCarrier;
    }
    
    /**
     * Get the tracking number
     * 
     * @return The tracking number
     */
    public String getTrackingNumber() {
        return trackingNumber;
    }
    
    /**
     * Set the tracking number
     * 
     * @param trackingNumber The tracking number to set
     */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }
    
    /**
     * Get the estimated delivery date
     * 
     * @return The estimated delivery date
     */
    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }
    
    /**
     * Set the estimated delivery date
     * 
     * @param estimatedDeliveryDate The estimated delivery date to set
     */
    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }
    
    /**
     * Check if the order can be cancelled
     * 
     * @return true if the order can be cancelled, false otherwise
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }
    
    /**
     * Check if the order is in a terminal state
     * 
     * @return true if the order is in a terminal state, false otherwise
     */
    public boolean isComplete() {
        return status != null && status.isTerminalState();
    }
    
    @Override
    public String toString() {
        return "OrderDto{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", userId=" + userId +
                ", status=" + status +
                ", totalAmount=" + totalAmount +
                ", orderDate=" + orderDate +
                ", itemCount=" + (orderItems != null ? orderItems.size() : 0) +
                '}';
    }
}