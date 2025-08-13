package com.gradlemedium204.orderprocessing.controller;

import com.gradlemedium204.orderprocessing.dto.CartDto;
import com.gradlemedium204.orderprocessing.service.CartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller handling shopping cart operations and cart management endpoints.
 * Provides endpoints for creating carts, retrieving cart information, adding/removing items,
 * and clearing carts.
 *
 * @author gradlemedium204
 * @version 1.0
 */
@RestController
@RequestMapping("/api/carts")
public class CartController {

    private static final Logger logger = LoggerFactory.getLogger(CartController.class);
    
    private final CartService cartService;
    
    /**
     * Constructor for CartController with required dependencies.
     *
     * @param cartService Service for cart operations
     */
    @Autowired
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    
    /**
     * Creates a new cart for a user.
     * If the user already has a cart, that cart is returned instead.
     *
     * @param userId The ID of the user for whom to create a cart
     * @return ResponseEntity containing the cart information
     */
    @PostMapping("/users/{userId}")
    public ResponseEntity<CartDto> createCart(@PathVariable("userId") Long userId) {
        logger.info("Received request to create cart for user: {}", userId);
        try {
            CartDto cartDto = cartService.createCart(userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(cartDto);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to create cart for user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error creating cart for user {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Gets cart for a specific user.
     *
     * @param userId The ID of the user
     * @return ResponseEntity containing the cart information
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<CartDto> getCart(@PathVariable("userId") Long userId) {
        logger.info("Received request to get cart for user: {}", userId);
        try {
            CartDto cartDto = cartService.getCartByUserId(userId);
            return ResponseEntity.ok(cartDto);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to get cart for user {}: {}", userId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error retrieving cart for user {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Adds an item to the cart.
     * If the item already exists in the cart, the quantity is updated.
     *
     * @param cartId The ID of the cart
     * @param productId The ID of the product to add
     * @param quantity The quantity to add
     * @return ResponseEntity containing the updated cart
     */
    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartDto> addItemToCart(
            @PathVariable("cartId") Long cartId,
            @RequestParam("productId") Long productId,
            @RequestParam("quantity") int quantity) {
        
        logger.info("Received request to add product {} with quantity {} to cart {}", productId, quantity, cartId);
        
        try {
            // Validate input
            if (quantity <= 0) {
                logger.warn("Invalid quantity {} for product {}", quantity, productId);
                return ResponseEntity.badRequest().build();
            }
            
            // Check product availability (optional pre-check)
            if (!cartService.validateProductAvailability(productId, quantity)) {
                logger.warn("Product {} not available in requested quantity {}", productId, quantity);
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            
            CartDto updatedCart = cartService.addItemToCart(cartId, productId, quantity);
            return ResponseEntity.ok(updatedCart);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to add item to cart {}: {}", cartId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error adding item to cart {}", cartId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Removes an item from the cart.
     *
     * @param cartId The ID of the cart
     * @param productId The ID of the product to remove
     * @return ResponseEntity containing the updated cart
     */
    @DeleteMapping("/{cartId}/items/{productId}")
    public ResponseEntity<CartDto> removeItemFromCart(
            @PathVariable("cartId") Long cartId,
            @PathVariable("productId") Long productId) {
        
        logger.info("Received request to remove product {} from cart {}", productId, cartId);
        
        try {
            CartDto updatedCart = cartService.removeItemFromCart(cartId, productId);
            return ResponseEntity.ok(updatedCart);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to remove item from cart {}: {}", cartId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error removing item from cart {}", cartId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Clears all items from the cart.
     *
     * @param cartId The ID of the cart to clear
     * @return ResponseEntity with no content if successful
     */
    @DeleteMapping("/{cartId}")
    public ResponseEntity<Void> clearCart(@PathVariable("cartId") Long cartId) {
        logger.info("Received request to clear cart {}", cartId);
        
        try {
            cartService.clearCart(cartId);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            logger.error("Failed to clear cart {}: {}", cartId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error clearing cart {}", cartId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Updates the quantity of an item in the cart.
     *
     * @param cartId The ID of the cart
     * @param productId The ID of the product to update
     * @param quantity The new quantity
     * @return ResponseEntity containing the updated cart
     */
    @PutMapping("/{cartId}/items/{productId}")
    public ResponseEntity<CartDto> updateCartItemQuantity(
            @PathVariable("cartId") Long cartId,
            @PathVariable("productId") Long productId,
            @RequestParam("quantity") int quantity) {
        
        logger.info("Received request to update quantity of product {} to {} in cart {}", 
                productId, quantity, cartId);
        
        try {
            if (quantity < 0) {
                logger.warn("Invalid quantity {} for product {}", quantity, productId);
                return ResponseEntity.badRequest().build();
            }
            
            CartDto updatedCart = cartService.updateCartItemQuantity(cartId, productId, quantity);
            return ResponseEntity.ok(updatedCart);
        } catch (IllegalArgumentException e) {
            logger.error("Failed to update item quantity in cart {}: {}", cartId, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Unexpected error updating item quantity in cart {}", cartId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // TODO: Add endpoint to merge anonymous cart with user cart after login
    
    // TODO: Add endpoint for retrieving abandoned carts
    
    // FIXME: Implement proper validation for request parameters
    
    // TODO: Consider adding request body validation using @Valid annotation
}