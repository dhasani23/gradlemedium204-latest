package com.gradlemedium204.orderprocessing.entity;

import com.gradlemedium204.common.entity.BaseEntity;
import com.gradlemedium204.orderprocessing.enums.OrderStatus;
import com.gradlemedium204.usermanagement.model.User;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Main order entity representing customer orders with order details, status, and metadata.
 * This class extends BaseEntity and includes order-specific fields like order number,
 * associated customer, ordered items, delivery addresses, and payment information.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {
    
    /**
     * Unique order number identifier used for external reference
     */
    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;
    
    /**
     * Customer who placed the order
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * List of items in the order
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems = new ArrayList<>();
    
    /**
     * Current status of the order
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;
    
    /**
     * Total amount of the order
     */
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
    
    /**
     * Shipping address for the order
     */
    @Column(name = "shipping_address", length = 500, nullable = false)
    private String shippingAddress;
    
    /**
     * Billing address for the order
     */
    @Column(name = "billing_address", length = 500, nullable = false)
    private String billingAddress;
    
    /**
     * Date and time when order was placed
     */
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;
    
    /**
     * Default constructor required by JPA
     */
    public Order() {
        this.totalAmount = BigDecimal.ZERO;
        this.status = OrderStatus.PENDING;
        this.orderDate = LocalDateTime.now();
    }
    
    /**
     * Constructor with essential order details
     * 
     * @param orderNumber Unique order number identifier
     * @param user Customer who placed the order
     * @param shippingAddress Shipping address for the order
     * @param billingAddress Billing address for the order
     */
    public Order(String orderNumber, User user, String shippingAddress, String billingAddress) {
        this();
        this.orderNumber = orderNumber;
        this.user = user;
        this.shippingAddress = shippingAddress;
        this.billingAddress = billingAddress;
    }
    
    /**
     * Gets the order number
     * 
     * @return The unique order number identifier
     */
    public String getOrderNumber() {
        return orderNumber;
    }
    
    /**
     * Sets the order number
     * 
     * @param orderNumber The unique order number identifier
     */
    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }
    
    /**
     * Gets the customer who placed the order
     * 
     * @return The user associated with this order
     */
    public User getUser() {
        return user;
    }
    
    /**
     * Sets the customer who placed the order
     * 
     * @param user The user to associate with this order
     */
    public void setUser(User user) {
        this.user = user;
    }
    
    /**
     * Gets the list of items in the order
     * 
     * @return List of order items
     */
    public List<OrderItem> getOrderItems() {
        return orderItems;
    }
    
    /**
     * Sets the list of items in the order
     * 
     * @param orderItems List of order items to set
     */
    public void setOrderItems(List<OrderItem> orderItems) {
        this.orderItems.clear();
        if (orderItems != null) {
            this.orderItems.addAll(orderItems);
            // Set bidirectional relationship
            orderItems.forEach(item -> item.setOrder(this));
        }
    }
    
    /**
     * Adds an item to the order and sets up bidirectional relationship
     * 
     * @param orderItem The order item to add
     */
    public void addOrderItem(OrderItem orderItem) {
        if (orderItem == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }
        
        this.orderItems.add(orderItem);
        orderItem.setOrder(this);
        
        // Recalculate total after adding new item
        calculateTotal();
    }
    
    /**
     * Removes an item from the order
     * 
     * @param orderItem The order item to remove
     * @return true if the item was removed, false otherwise
     */
    public boolean removeOrderItem(OrderItem orderItem) {
        boolean removed = this.orderItems.remove(orderItem);
        if (removed) {
            orderItem.setOrder(null);
            // Recalculate total after removing item
            calculateTotal();
        }
        return removed;
    }
    
    /**
     * Gets the current status of the order
     * 
     * @return The order status
     */
    public OrderStatus getStatus() {
        return status;
    }
    
    /**
     * Sets the current status of the order
     * 
     * @param status The order status to set
     */
    public void setStatus(OrderStatus status) {
        // Validate status transition
        if (this.status != null && !this.status.canTransitionTo(status)) {
            // FIXME: This should throw a specific exception - add proper exception handling
            throw new IllegalStateException("Invalid status transition from " + this.status + " to " + status);
        }
        this.status = status;
    }
    
    /**
     * Gets the total amount of the order
     * 
     * @return The total order amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Sets the total amount of the order
     * 
     * @param totalAmount The total order amount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        if (totalAmount == null) {
            throw new IllegalArgumentException("Total amount cannot be null");
        }
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative");
        }
        this.totalAmount = totalAmount;
    }
    
    /**
     * Gets the shipping address for the order
     * 
     * @return The shipping address
     */
    public String getShippingAddress() {
        return shippingAddress;
    }
    
    /**
     * Sets the shipping address for the order
     * 
     * @param shippingAddress The shipping address to set
     */
    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }
    
    /**
     * Gets the billing address for the order
     * 
     * @return The billing address
     */
    public String getBillingAddress() {
        return billingAddress;
    }
    
    /**
     * Sets the billing address for the order
     * 
     * @param billingAddress The billing address to set
     */
    public void setBillingAddress(String billingAddress) {
        this.billingAddress = billingAddress;
    }
    
    /**
     * Gets the date and time when order was placed
     * 
     * @return The order date
     */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }
    
    /**
     * Sets the date and time when order was placed
     * 
     * @param orderDate The order date to set
     */
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }
    
    /**
     * Calculates total order amount based on order items
     * 
     * @return The calculated total order amount
     */
    public BigDecimal calculateTotal() {
        if (orderItems == null || orderItems.isEmpty()) {
            this.totalAmount = BigDecimal.ZERO;
        } else {
            this.totalAmount = orderItems.stream()
                    .map(item -> item.getTotalPrice())
                    .reduce(BigDecimal.ZERO, (subtotal, price) -> subtotal.add(price));
        }
        return this.totalAmount;
    }
    
    /**
     * Check if the order can be cancelled
     * 
     * @return true if the order status allows cancellation
     */
    public boolean canBeCancelled() {
        return status != null && status.canBeCancelled();
    }
    
    /**
     * Check if the order has been shipped
     * 
     * @return true if the order has been shipped or delivered
     */
    public boolean isShipped() {
        return status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED;
    }
    
    /**
     * Check if the order is in a terminal state (completed or cancelled)
     * 
     * @return true if the order is in a terminal state
     */
    public boolean isComplete() {
        return status != null && status.isTerminalState();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        Order order = (Order) o;
        return Objects.equals(orderNumber, order.orderNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), orderNumber);
    }
    
    @Override
    public String toString() {
        return "Order{" +
                "orderNumber='" + orderNumber + '\'' +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", status=" + status +
                ", totalAmount=" + totalAmount +
                ", orderDate=" + orderDate +
                ", itemCount=" + (orderItems != null ? orderItems.size() : 0) +
                '}';
    }
    
    /**
     * Validates the order data for consistency and business rules
     * 
     * @return true if the order is valid
     */
    public boolean validate() {
        // TODO: Implement comprehensive order validation logic
        // Check for required fields
        if (orderNumber == null || orderNumber.trim().isEmpty()) {
            return false;
        }
        if (user == null) {
            return false;
        }
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            return false;
        }
        if (billingAddress == null || billingAddress.trim().isEmpty()) {
            return false;
        }
        if (orderItems == null || orderItems.isEmpty()) {
            return false;
        }
        
        return true;
    }
}