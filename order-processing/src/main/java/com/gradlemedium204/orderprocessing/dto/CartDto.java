package com.gradlemedium204.orderprocessing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Data transfer object for cart information exchange between layers.
 * This DTO represents a shopping cart with its items and related metadata.
 */
public class CartDto {
    
    private Long cartId;
    private Long userId;
    private List<CartItemDto> cartItems;
    private BigDecimal totalAmount;
    private String sessionId;
    private LocalDateTime lastModified;
    
    /**
     * Default constructor initializing empty collections
     */
    public CartDto() {
        this.cartItems = new ArrayList<>();
        this.totalAmount = BigDecimal.ZERO;
    }
    
    /**
     * Parameterized constructor
     * 
     * @param cartId The cart identifier
     * @param userId The user ID who owns the cart
     * @param sessionId The session identifier
     * @param lastModified The last modification date
     */
    public CartDto(Long cartId, Long userId, String sessionId, LocalDateTime lastModified) {
        this();
        this.cartId = cartId;
        this.userId = userId;
        this.sessionId = sessionId;
        this.lastModified = lastModified;
    }
    
    /**
     * Gets the cart ID
     * 
     * @return The cart ID
     */
    public Long getCartId() {
        return cartId;
    }
    
    /**
     * Sets the cart ID
     * 
     * @param cartId The cart ID to set
     */
    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }
    
    /**
     * Gets the user ID
     * 
     * @return The user ID who owns the cart
     */
    public Long getUserId() {
        return userId;
    }
    
    /**
     * Sets the user ID
     * 
     * @param userId The user ID to set
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    /**
     * Gets the cart items
     * 
     * @return List of cart items
     */
    public List<CartItemDto> getCartItems() {
        return cartItems;
    }
    
    /**
     * Sets the cart items
     * 
     * @param cartItems The list of cart items to set
     */
    public void setCartItems(List<CartItemDto> cartItems) {
        this.cartItems = cartItems != null ? cartItems : new ArrayList<>();
        // Update total when items are set
        calculateTotal();
    }
    
    /**
     * Gets the total amount
     * 
     * @return The total cart amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Sets the total amount
     * 
     * @param totalAmount The total amount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }
    
    /**
     * Gets the session ID
     * 
     * @return The session identifier
     */
    public String getSessionId() {
        return sessionId;
    }
    
    /**
     * Sets the session ID
     * 
     * @param sessionId The session identifier to set
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    /**
     * Gets the last modified date
     * 
     * @return The last modification date
     */
    public LocalDateTime getLastModified() {
        return lastModified;
    }
    
    /**
     * Sets the last modified date
     * 
     * @param lastModified The last modification date to set
     */
    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }
    
    /**
     * Adds a cart item to the cart
     * 
     * @param cartItem The cart item to add
     */
    public void addCartItem(CartItemDto cartItem) {
        if (cartItem == null) {
            return;
        }
        
        // Check if the product already exists in the cart
        for (CartItemDto existingItem : cartItems) {
            if (Objects.equals(existingItem.getProductId(), cartItem.getProductId())) {
                // Increase the quantity instead of adding a duplicate item
                existingItem.setQuantity(existingItem.getQuantity() + cartItem.getQuantity());
                calculateTotal(); // Update the total amount
                return;
            }
        }
        
        // If product not found, add as new item
        cartItems.add(cartItem);
        calculateTotal(); // Update the total amount
        
        // Update last modified date
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Calculates total cart amount by summing the total prices of all items
     * 
     * @return The calculated total amount
     */
    public BigDecimal calculateTotal() {
        BigDecimal calculatedTotal = BigDecimal.ZERO;
        
        if (cartItems != null) {
            for (CartItemDto item : cartItems) {
                if (item != null && item.getUnitPrice() != null) {
                    BigDecimal itemTotal = item.getTotalPrice();
                    if (itemTotal != null) {
                        calculatedTotal = calculatedTotal.add(itemTotal);
                    }
                }
            }
        }
        
        // Update the total amount field
        this.totalAmount = calculatedTotal;
        return calculatedTotal;
    }
    
    /**
     * Removes a cart item by product ID
     * 
     * @param productId The ID of the product to remove
     * @return true if item was removed, false if not found
     */
    public boolean removeCartItem(Long productId) {
        if (productId == null) {
            return false;
        }
        
        boolean removed = cartItems.removeIf(item -> Objects.equals(item.getProductId(), productId));
        if (removed) {
            calculateTotal();
            this.lastModified = LocalDateTime.now();
        }
        return removed;
    }
    
    /**
     * Checks if the cart is empty
     * 
     * @return true if the cart has no items
     */
    public boolean isEmpty() {
        return cartItems == null || cartItems.isEmpty();
    }
    
    /**
     * Gets the number of items in the cart
     * 
     * @return The number of distinct items in the cart
     */
    public int getItemCount() {
        return cartItems == null ? 0 : cartItems.size();
    }
    
    /**
     * Gets the total quantity of all items in the cart
     * 
     * @return The total quantity
     */
    public int getTotalQuantity() {
        if (cartItems == null) {
            return 0;
        }
        
        int totalQuantity = 0;
        for (CartItemDto item : cartItems) {
            totalQuantity += item.getQuantity();
        }
        return totalQuantity;
    }
    
    // TODO: Add cart validation methods to check inventory availability
    
    // FIXME: Handle precision issues with BigDecimal calculations
    
    @Override
    public String toString() {
        return "CartDto{" +
                "cartId=" + cartId +
                ", userId=" + userId +
                ", cartItems=" + (cartItems != null ? cartItems.size() : 0) +
                ", totalAmount=" + totalAmount +
                ", sessionId='" + sessionId + '\'' +
                ", lastModified=" + lastModified +
                '}';
    }
}