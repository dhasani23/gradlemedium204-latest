package com.gradlemedium204.orderprocessing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data transfer object for cart item information.
 * This DTO is used to transfer cart item data between different layers of the application.
 */
public class CartItemDto {
    
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private LocalDateTime addedDate;
    
    /**
     * Default constructor
     */
    public CartItemDto() {
    }
    
    /**
     * Parameterized constructor for creating a cart item with all necessary information
     * 
     * @param productId The product identifier
     * @param productName The product name
     * @param quantity The quantity of the product in cart
     * @param unitPrice The unit price of the product
     * @param addedDate The date when the item was added to cart
     */
    public CartItemDto(Long productId, String productName, int quantity, BigDecimal unitPrice, LocalDateTime addedDate) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.addedDate = addedDate;
    }
    
    /**
     * Gets the cart item ID
     * 
     * @return The cart item ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Sets the cart item ID
     * 
     * @param id The cart item ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Gets the cart item ID (alias for getId())
     * 
     * @return The cart item ID
     */
    public Long getCartItemId() {
        return id;
    }
    
    /**
     * Sets the cart item ID (alias for setId())
     * 
     * @param cartItemId The cart item ID to set
     */
    public void setCartItemId(Long cartItemId) {
        this.id = cartItemId;
    }
    
    /**
     * Gets the product ID
     * 
     * @return The product ID
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Sets the product ID
     * 
     * @param productId The product ID to set
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Gets the product name
     * 
     * @return The product name
     */
    public String getProductName() {
        return productName;
    }
    
    /**
     * Sets the product name
     * 
     * @param productName The product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    /**
     * Gets the quantity
     * 
     * @return The quantity in cart
     */
    public int getQuantity() {
        return quantity;
    }
    
    /**
     * Sets the quantity
     * 
     * @param quantity The quantity to set
     */
    public void setQuantity(int quantity) {
        // TODO: Add validation to ensure quantity is not negative
        this.quantity = quantity;
    }
    
    /**
     * Gets the unit price
     * 
     * @return The unit price
     */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
    
    /**
     * Sets the unit price
     * 
     * @param unitPrice The unit price to set
     */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
    
    /**
     * Gets the subtotal (unit price * quantity)
     * 
     * @return The subtotal
     */
    public BigDecimal getSubtotal() {
        if (subtotal == null) {
            return getTotalPrice();
        }
        return subtotal;
    }
    
    /**
     * Sets the subtotal
     * 
     * @param subtotal The subtotal to set
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    /**
     * Gets the date added to cart
     * 
     * @return The date when item was added to cart
     */
    public LocalDateTime getAddedDate() {
        return addedDate;
    }
    
    /**
     * Sets the date added to cart
     * 
     * @param addedDate The date to set
     */
    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }
    
    /**
     * Gets total price for this item (quantity * unitPrice)
     * 
     * @return The total price for this cart item
     */
    public BigDecimal getTotalPrice() {
        if (unitPrice == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
    
    @Override
    public String toString() {
        return "CartItemDto{" +
                "id=" + id +
                ", productId=" + productId +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                ", addedDate=" + addedDate +
                '}';
    }
}