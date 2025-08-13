package com.gradlemedium204.orderprocessing.repository;

import com.gradlemedium204.orderprocessing.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for cart data access operations and cart management queries.
 * This interface provides methods to find carts by various criteria, including user ID,
 * session ID, and modification date. It also supports cart deletion operations.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    
    /**
     * Finds a cart by user ID.
     * Each user can have only one active cart at a time, so this returns an Optional.
     * 
     * @param userId The ID of the user whose cart to find
     * @return Optional containing the cart if found, or empty if no cart exists for the user
     */
    Optional<Cart> findByUserId(Long userId);
    
    /**
     * Finds a cart by session ID.
     * Session IDs are used for anonymous carts (users not logged in).
     * 
     * @param sessionId The session ID associated with the cart
     * @return Optional containing the cart if found, or empty if no cart exists for the session
     */
    Optional<Cart> findBySessionId(String sessionId);
    
    /**
     * Finds all carts that haven't been modified since a specific date.
     * This method is useful for identifying abandoned carts that could be
     * candidates for cleanup or promotional reminders.
     * 
     * @param lastModified Timestamp to compare against cart's last modification date
     * @return List of carts that haven't been modified since the specified date
     */
    List<Cart> findByLastModifiedBefore(LocalDateTime lastModified);
    
    /**
     * Deletes the cart associated with a specific user.
     * This is typically used when a cart is converted to an order or when
     * explicitly clearing a user's shopping cart.
     * 
     * @param userId The ID of the user whose cart should be deleted
     */
    void deleteByUserId(Long userId);
    
    /**
     * Finds active carts with items and last modified before the specified time.
     * This is useful for identifying abandoned carts that have items in them.
     * 
     * @param lastModified Timestamp to compare against cart's last modification date
     * @return List of carts with items that haven't been modified since the specified date
     * @TODO Implement custom query to filter carts with items count > 0
     */
    // TODO: Implement a custom query to find abandoned carts with items
    // @Query("SELECT c FROM Cart c WHERE c.lastModified < :lastModified AND SIZE(c.cartItems) > 0")
    // List<Cart> findAbandonedCartsWithItems(LocalDateTime lastModified);
    
    /**
     * Finds all carts associated with a specific user.
     * This could return multiple carts if the system allows users to have
     * multiple carts (e.g., wishlists, saved carts, etc.).
     * 
     * @param userId The ID of the user whose carts to find
     * @return List of carts belonging to the specified user
     * @TODO Implement if multiple carts per user are supported
     */
    // FIXME: Currently the system supports only one active cart per user
    // Consider implementing this if multiple cart support is added
    // List<Cart> findAllByUserId(Long userId);
}