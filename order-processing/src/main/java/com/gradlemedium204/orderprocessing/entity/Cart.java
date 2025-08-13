package com.gradlemedium204.orderprocessing.entity;

import com.gradlemedium204.common.entity.BaseEntity;
import com.gradlemedium204.usermanagement.model.User;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Shopping cart entity for managing customer cart items before order creation.
 * This class represents a user's shopping cart that contains items the user
 * intends to purchase. The cart maintains a list of cart items and calculates
 * the total amount.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Entity
@Table(name = "carts")
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class Cart extends BaseEntity {

    /**
     * User who owns this cart. Can be null for anonymous shopping carts.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * List of items in the cart. Each cart item represents a product with quantity.
     */
    @OneToMany(
        mappedBy = "cart",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<CartItem> cartItems = new ArrayList<>();

    /**
     * Total amount of items in cart. This is calculated based on the prices and quantities
     * of all items in the cart.
     */
    @Column(name = "total_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * Session identifier for anonymous carts. This allows tracking carts for users
     * who are not logged in.
     */
    @Column(name = "session_id", length = 100)
    private String sessionId;

    /**
     * Last modification timestamp. This is updated whenever the cart contents change.
     */
    @Column(name = "last_modified")
    private LocalDateTime lastModified;

    /**
     * Get the session identifier for anonymous carts.
     * 
     * @return The session ID
     */
    public String getSessionId() {
        return sessionId;
    }
    
    /**
     * Set the session identifier for anonymous carts.
     * 
     * @param sessionId The session ID to set
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    /**
     * Get the last modification timestamp.
     * 
     * @return The last modified timestamp
     */
    public LocalDateTime getLastModified() {
        return lastModified;
    }
    
    /**
     * Set the last modification timestamp.
     * 
     * @param lastModified The timestamp to set
     */
    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }
    
    /**
     * Get the total amount of items in cart.
     * 
     * @return The total amount
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    /**
     * Set the total amount of items in cart.
     * 
     * @param totalAmount The total amount to set
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    /**
     * Get the user who owns this cart.
     * 
     * @return The user
     */
    public User getUser() {
        return user;
    }
    
    /**
     * Set the user who owns this cart.
     * 
     * @param user The user to set
     */
    public void setUser(User user) {
        this.user = user;
    }
    
    /**
     * Get the list of items in the cart.
     * 
     * @return The cart items
     */
    public List<CartItem> getCartItems() {
        return cartItems;
    }
    
    /**
     * Set the list of items in the cart.
     * 
     * @param cartItems The cart items to set
     */
    public void setCartItems(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    /**
     * Adds an item to the cart. If the item already exists in the cart (same product),
     * the quantity will be updated instead of adding a new item.
     *
     * @param cartItem The cart item to add to the cart
     */
    public void addCartItem(CartItem cartItem) {
        // Ensure the cart item references this cart
        cartItem.setCart(this);
        
        // Check if the product already exists in the cart
        boolean itemExists = false;
        
        for (CartItem existingItem : cartItems) {
            // If product ID matches, update quantity instead of adding new item
            if (Objects.equals(existingItem.getProduct().getId(), cartItem.getProduct().getId())) {
                existingItem.setQuantity(existingItem.getQuantity() + cartItem.getQuantity());
                existingItem.setSubtotal(existingItem.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(existingItem.getQuantity())));
                itemExists = true;
                break;
            }
        }
        
        // If item doesn't exist, add it to the cart
        if (!itemExists) {
            cartItems.add(cartItem);
        }
        
        // Update cart metadata
        updateLastModified();
        calculateTotal();
    }

    /**
     * Removes an item from the cart.
     *
     * @param cartItem The cart item to remove from the cart
     */
    public void removeCartItem(CartItem cartItem) {
        // Find and remove the cart item
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            if (Objects.equals(item.getId(), cartItem.getId())) {
                cartItems.remove(i);
                break;
            }
        }
        
        // Update cart metadata
        updateLastModified();
        calculateTotal();
    }

    /**
     * Calculates the total amount of all items in the cart.
     * This method iterates through all cart items and sums their subtotals.
     *
     * @return The total amount as BigDecimal
     */
    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        
        for (CartItem item : cartItems) {
            if (item.getSubtotal() != null) {
                total = total.add(item.getSubtotal());
            }
        }
        
        this.totalAmount = total;
        return total;
    }

    /**
     * Clears all items from the cart.
     * This method removes all cart items and resets the total amount to zero.
     */
    public void clearCart() {
        cartItems.clear();
        totalAmount = BigDecimal.ZERO;
        updateLastModified();
    }
    
    /**
     * Updates the last modified timestamp to the current time.
     */
    private void updateLastModified() {
        this.lastModified = LocalDateTime.now();
    }
    
    /**
     * Returns whether this cart is anonymous (not associated with a user).
     * 
     * @return true if this is an anonymous cart, false otherwise
     */
    public boolean isAnonymous() {
        return user == null;
    }
    
    /**
     * Returns the number of items in the cart.
     * 
     * @return the number of distinct cart items
     */
    public int getItemCount() {
        return cartItems.size();
    }
    
    /**
     * Returns the total quantity of all items in the cart.
     * 
     * @return the sum of all item quantities
     */
    public int getTotalQuantity() {
        int totalQty = 0;
        for (CartItem item : cartItems) {
            totalQty += item.getQuantity();
        }
        return totalQty;
    }
    
    /**
     * Pre-update hook to ensure the last modified timestamp is updated.
     * This works in conjunction with BaseEntity's preUpdate method.
     */
    @PreUpdate
    protected void onUpdate() {
        // Update last modified timestamp
        this.lastModified = LocalDateTime.now();
        
        // TODO: Implement cart expiration for abandoned carts
    }
    
    /**
     * Pre-persist hook to initialize the cart.
     * This works in conjunction with BaseEntity's prePersist method.
     */
    @PrePersist
    protected void onCreate() {
        // Initialize last modified timestamp
        this.lastModified = LocalDateTime.now();
        
        // FIXME: Ensure session ID is properly set for anonymous carts
    }
}