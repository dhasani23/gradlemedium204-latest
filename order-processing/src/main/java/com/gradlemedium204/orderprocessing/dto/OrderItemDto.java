package com.gradlemedium204.orderprocessing.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Data Transfer Object for Order Item information.
 * This class is used to transfer order item data between the service layer and clients.
 */
public class OrderItemDto {
    
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    
    /**
     * Default constructor
     */
    public OrderItemDto() {
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param productId Product ID
     * @param productName Product name
     * @param quantity Quantity
     * @param unitPrice Unit price
     */
    public OrderItemDto(Long productId, String productName, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }
    
    /**
     * Get the order item ID
     * 
     * @return The order item ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the order item ID
     * 
     * @param id The order item ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get the product ID
     * 
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Set the product ID
     * 
     * @param productId The product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Get the product name
     * 
     * @return The product name
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Set the product name
     * 
     * @param productName The product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    /**
     * Get the quantity
     * 
     * @return The quantity
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Set the quantity and recalculate the total price
     * 
     * @param quantity The quantity to set
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateTotalPrice();
    }
    
    /**
     * Get the unit price
     * 
     * @return The unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Set the unit price and recalculate the total price
     * 
     * @param unitPrice The unit price to set
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateTotalPrice();
    }
    
    /**
     * Get the total price
     * 
     * @return The total price
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    /**
     * Set the total price
     * 
     * @param totalPrice The total price to set
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    /**
     * Calculate the total price based on unit price and quantity
     * 
     * @return The calculated total price
     */
    public BigDecimal calculateTotalPrice() {
        if (unitPrice == null || quantity <= 0) {
            totalPrice = BigDecimal.ZERO;
        } else {
            totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
        }
        return totalPrice;
    }
    
    @Override
    public String toString() {
        return "OrderItemDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", totalPrice=" + totalPrice +
                '}';
    }
}