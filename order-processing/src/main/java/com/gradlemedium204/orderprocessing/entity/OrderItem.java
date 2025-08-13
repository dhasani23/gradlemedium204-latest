package com.gradlemedium204.orderprocessing.entity;

import com.gradlemedium204.common.entity.BaseEntity;
import com.gradlemedium204.productcatalog.model.Product;

import javax.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Order item entity representing individual products within an order.
 * This class represents a line item in an order, capturing product details,
 * quantity, pricing information and the relationship with the parent order.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Entity
@Table(name = "order_items")
public class OrderItem extends BaseEntity {
    
    /**
     * The product associated with this order item
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    /**
     * Quantity of the product ordered
     */
    @Column(name = "quantity", nullable = false)
    private int quantity;
    
    /**
     * Unit price of the product at time of order
     * Stored separately from product price to preserve historical pricing
     */
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    /**
     * Total price for this line item (quantity * unit price)
     */
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
    
    /**
     * Order this item belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    /**
     * Default constructor required by JPA
     */
    public OrderItem() {
        this.quantity = 0;
        this.unitPrice = BigDecimal.ZERO;
        this.totalPrice = BigDecimal.ZERO;
    }
    
    /**
     * Constructor with essential order item details
     * 
     * @param product The product associated with this order item
     * @param quantity Quantity of the product ordered
     * @param unitPrice Unit price of the product at time of order
     */
    public OrderItem(Product product, int quantity, BigDecimal unitPrice) {
        this();
        this.product = product;
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        calculateTotalPrice();
    }
    
    /**
     * Gets the product associated with this order item
     * 
     * @return The product
     */
    public Product getProduct() {
        return product;
    }
    
    /**
     * Sets the product associated with this order item
     * 
     * @param product The product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Gets the quantity of the product ordered
     * 
     * @return The quantity
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Sets the quantity of the product ordered and recalculates the total price
     * 
     * @param quantity The quantity to set
     * @throws IllegalArgumentException if quantity is negative
     */
    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.quantity = quantity;
        calculateTotalPrice();
    }
    
    /**
     * Gets the unit price of the product at time of order
     * 
     * @return The unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Sets the unit price of the product and recalculates the total price
     * 
     * @param unitPrice The unit price to set
     * @throws IllegalArgumentException if unit price is null or negative
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null) {
            throw new IllegalArgumentException("Unit price cannot be null");
        }
        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative");
        }
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }
    
    /**
     * Gets the total price for this line item
     * 
     * @return The total price
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     * Sets the total price for this line item
     * 
     * @param totalPrice The total price to set
     * @throws IllegalArgumentException if total price is null or negative
     */
    private void setTotalPrice(BigDecimal totalPrice) {
        if (totalPrice == null) {
            throw new IllegalArgumentException("Total price cannot be null");
        }
        if (totalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total price cannot be negative");
        }
        this.totalPrice = totalPrice;
    }
    
    /**
     * Gets the order this item belongs to
     * 
     * @return The parent order
     */
    public Order getOrder() {
        return order;
    }
    
    /**
     * Sets the order this item belongs to
     * 
     * @param order The parent order to set
     */
    public void setOrder(Order order) {
        this.order = order;
    }
    
    /**
     * Calculates total price for this line item (quantity * unit price)
     * 
     * @return The calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (this.unitPrice == null || this.quantity <= 0) {
            this.totalPrice = BigDecimal.ZERO;
        } else {
            this.totalPrice = this.unitPrice.multiply(new BigDecimal(this.quantity))
                .setScale(2, RoundingMode.HALF_UP);
        }
        return this.totalPrice;
    }
    
    /**
     * Validates if the order item has all required information
     * 
     * @return true if the order item is valid
     */
    public boolean isValid() {
        // Check if all required fields are set
        if (product == null) {
            return false;
        }
        if (quantity <= 0) {
            return false;
        }
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        // TODO: Add more validation logic for order items
        
        return true;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(getId(), orderItem.getId()) &&
               Objects.equals(product, orderItem.product) &&
               Objects.equals(order, orderItem.order);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), product, order);
    }
    
    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.toString() : "null") +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
}