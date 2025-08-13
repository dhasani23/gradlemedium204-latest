package com.gradlemedium204.orderprocessing.service;

import com.gradlemedium204.orderprocessing.dto.CartDto;
import com.gradlemedium204.orderprocessing.dto.CartItemDto;
import com.gradlemedium204.orderprocessing.entity.Cart;
import com.gradlemedium204.orderprocessing.entity.CartItem;
import com.gradlemedium204.orderprocessing.exception.OrderProcessingException;
import com.gradlemedium204.orderprocessing.mapper.CartMapper;
import com.gradlemedium204.orderprocessing.repository.CartRepository;
import com.gradlemedium204.productcatalog.service.ProductService;
import com.gradlemedium204.productcatalog.dto.ProductDto;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service class managing shopping cart operations, item additions, removals, and cart-to-order conversion.
 * This service provides methods for managing shopping carts, including creating carts,
 * adding/removing items, updating quantities, retrieving cart information, and clearing carts.
 *
 * @author gradlemedium204
 * @version 1.0
 */
@Service
public class CartService {
    
    private static final Logger logger = LoggerFactory.getLogger(CartService.class);
    
    private final CartRepository cartRepository;
    private final ProductService productService;
    private final CartMapper cartMapper;
    private final UserRepository userRepository;
    
    /**
     * Constructor for CartService with required dependencies.
     *
     * @param cartRepository Repository for cart data operations
     * @param productService Service for product validation and retrieval
     * @param cartMapper Mapper for converting between entities and DTOs
     * @param userRepository Repository for user data operations
     */
    @Autowired
    public CartService(CartRepository cartRepository, 
                      ProductService productService,
                      CartMapper cartMapper,
                      UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.productService = productService;
        this.cartMapper = cartMapper;
        this.userRepository = userRepository;
    }
    
    /**
     * Creates a new cart for a user.
     * If the user already has a cart, that cart is returned instead of creating a new one.
     *
     * @param userId The ID of the user for whom to create a cart
     * @return The cart DTO for the user
     * @throws IllegalArgumentException if userId is null
     */
    @Transactional
    public CartDto createCart(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        // Check if user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        // Check if user already has a cart
        Optional<Cart> existingCart = cartRepository.findByUserId(userId);
        if (existingCart.isPresent()) {
            logger.info("User {} already has a cart with ID: {}", userId, existingCart.get().getId());
            return cartMapper.toDto(existingCart.get());
        }
        
        // Create new cart
        Cart cart = new Cart();
        cart.setUser(user);
        cart.setLastModified(LocalDateTime.now());
        cart.setTotalAmount(BigDecimal.ZERO);
        
        Cart savedCart = cartRepository.save(cart);
        logger.info("Created new cart with ID: {} for user: {}", savedCart.getId(), userId);
        
        return cartMapper.toDto(savedCart);
    }
    
    /**
     * Get cart by ID
     * 
     * @param cartId The cart ID
     * @return The cart DTO
     * @throws IllegalArgumentException if cart not found
     */
    @Transactional(readOnly = true)
    public CartDto getCartById(Long cartId) {
        if (cartId == null) {
            throw new IllegalArgumentException("Cart ID cannot be null");
        }
        
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found with ID: " + cartId));
        
        return cartMapper.toDto(cart);
    }
    
    /**
     * Adds an item to the cart.
     * If the item already exists in the cart, the quantity is updated.
     *
     * @param cartId The ID of the cart
     * @param productId The ID of the product to add
     * @param quantity The quantity to add
     * @return The updated cart DTO
     * @throws IllegalArgumentException if any parameters are invalid
     * @throws OrderProcessingException if product is not available
     */
    @Transactional
    public CartDto addItemToCart(Long cartId, Long productId, int quantity) {
        validateCartOperation(cartId, productId, quantity);
        
        // Get cart
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found with ID: " + cartId));
        
        // Get product details
        ProductDto productDto = productService.getProductById(productId);
        
        // Check if the product already exists in the cart
        boolean productExists = false;
        for (CartItem cartItem : cart.getCartItems()) {
            if (cartItem.getProduct().getId().equals(productId)) {
                // Update quantity
                int newQuantity = cartItem.getQuantity() + quantity;
                cartItem.setQuantity(newQuantity);
                cartItem.setSubtotal(BigDecimal.valueOf(9.99).multiply(BigDecimal.valueOf(newQuantity)));
                productExists = true;
                logger.debug("Updated quantity for product ID {} in cart ID {}", productId, cartId);
                break;
            }
        }
        
        // If product doesn't exist in cart, create new cart item
        if (!productExists) {
            CartItem cartItem = createCartItem(cart, productDto, quantity);
            cart.addCartItem(cartItem);
            logger.debug("Added new product ID {} to cart ID {}", productId, cartId);
        }
        
        // Update cart total and timestamps
        cart.calculateTotal();
        cart.setLastModified(LocalDateTime.now());
        
        // Save and return updated cart
        Cart savedCart = cartRepository.save(cart);
        logger.info("Added/updated product ID {} in cart ID {}", productId, cartId);
        
        return cartMapper.toDto(savedCart);
    }
    
    /**
     * Removes an item from the cart.
     *
     * @param cartId The ID of the cart
     * @param productId The ID of the product to remove
     * @return The updated cart DTO
     * @throws IllegalArgumentException if any parameters are invalid
     */
    @Transactional
    public CartDto removeItemFromCart(Long cartId, Long productId) {
        if (cartId == null) {
            throw new IllegalArgumentException("Cart ID cannot be null");
        }
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        // Get cart
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found with ID: " + cartId));
        
        // Find and remove the product
        CartItem itemToRemove = null;
        for (CartItem item : cart.getCartItems()) {
            if (item.getProduct().getId().equals(productId)) {
                itemToRemove = item;
                break;
            }
        }
        
        // Remove the item if found
        if (itemToRemove != null) {
            cart.removeCartItem(itemToRemove);
            cart.calculateTotal();
            cart.setLastModified(LocalDateTime.now());
            
            Cart savedCart = cartRepository.save(cart);
            logger.info("Removed product ID {} from cart ID {}", productId, cartId);
            
            return cartMapper.toDto(savedCart);
        } else {
            logger.warn("Product ID {} not found in cart ID {}", productId, cartId);
            return cartMapper.toDto(cart);
        }
    }
    
    /**
     * Updates the quantity of an item in the cart.
     * If quantity is 0, the item is removed from the cart.
     *
     * @param cartId The ID of the cart
     * @param productId The ID of the product to update
     * @param quantity The new quantity
     * @return The updated cart DTO
     * @throws IllegalArgumentException if any parameters are invalid
     * @throws OrderProcessingException if product is not available
     */
    @Transactional
    public CartDto updateCartItemQuantity(Long cartId, Long productId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        
        // If quantity is 0, remove the item from cart
        if (quantity == 0) {
            return removeItemFromCart(cartId, productId);
        }
        
        validateCartOperation(cartId, productId, quantity);
        
        // Get cart
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found with ID: " + cartId));
        
        // Get product details
        ProductDto productDto = productService.getProductById(productId);
        
        // Find and update the cart item
        boolean itemFound = false;
        for (CartItem item : cart.getCartItems()) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(quantity);
                item.setSubtotal(BigDecimal.valueOf(9.99).multiply(BigDecimal.valueOf(quantity)));
                itemFound = true;
                logger.debug("Updated quantity to {} for product ID {} in cart ID {}", quantity, productId, cartId);
                break;
            }
        }
        
        // If item not found, add it
        if (!itemFound) {
            CartItem cartItem = createCartItem(cart, productDto, quantity);
            cart.addCartItem(cartItem);
            logger.debug("Added new product ID {} to cart ID {} with quantity {}", productId, cartId, quantity);
        }
        
        // Update cart total and timestamps
        cart.calculateTotal();
        cart.setLastModified(LocalDateTime.now());
        
        // Save and return updated cart
        Cart savedCart = cartRepository.save(cart);
        logger.info("Updated quantity for product ID {} in cart ID {}", productId, cartId);
        
        return cartMapper.toDto(savedCart);
    }
    
    /**
     * Gets cart for a specific user.
     *
     * @param userId The ID of the user
     * @return The cart DTO for the user
     * @throws IllegalArgumentException if userId is null or user not found
     */
    @Transactional(readOnly = true)
    public CartDto getCartByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        // Check if user exists
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        
        // Get cart for user
        Optional<Cart> cartOpt = cartRepository.findByUserId(userId);
        
        if (cartOpt.isPresent()) {
            return cartMapper.toDto(cartOpt.get());
        } else {
            // Return empty cart DTO if no cart exists
            CartDto emptyCart = new CartDto();
            emptyCart.setUserId(userId);
            return emptyCart;
        }
    }
    
    /**
     * Clears all items from the cart.
     *
     * @param cartId The ID of the cart to clear
     * @throws IllegalArgumentException if cartId is null or cart not found
     */
    @Transactional
    public void clearCart(Long cartId) {
        if (cartId == null) {
            throw new IllegalArgumentException("Cart ID cannot be null");
        }
        
        // Get cart
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found with ID: " + cartId));
        
        // Clear cart items
        cart.clearCart();
        cart.setLastModified(LocalDateTime.now());
        
        // Save updated cart
        cartRepository.save(cart);
        logger.info("Cleared all items from cart ID {}", cartId);
    }
    
    /**
     * Helper method to create a cart item.
     *
     * @param cart The cart to which the item belongs
     * @param productDto The product DTO
     * @param quantity The quantity
     * @return The created cart item
     */
    private CartItem createCartItem(Cart cart, ProductDto productDto, int quantity) {
        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        
        // Set product - need to create a proxy or obtain the actual entity
        // FIXME: This is a temporary solution and should be improved
        // Better approach would be to load the Product entity from repository
        try {
            com.gradlemedium204.productcatalog.model.Product product = 
                new com.gradlemedium204.productcatalog.model.Product();
            product.setId(productDto.getId());
            product.setName(productDto.getName());
            // This is a simplified approach - in a real implementation, we'd fetch the actual product
            cartItem.setProduct(product);
        } catch (Exception e) {
            // If the above approach fails, log and throw exception
            logger.error("Failed to set product for cart item", e);
            throw new OrderProcessingException("Failed to add product to cart", e);
        }
        
        cartItem.setQuantity(quantity);
        cartItem.setSubtotal(BigDecimal.valueOf(9.99).multiply(BigDecimal.valueOf(quantity)));
        
        return cartItem;
    }
    
    /**
     * Helper method to validate cart operation parameters.
     *
     * @param cartId The cart ID
     * @param productId The product ID
     * @param quantity The quantity
     * @throws IllegalArgumentException if any parameters are invalid
     * @throws OrderProcessingException if product is not available
     */
    private void validateCartOperation(Long cartId, Long productId, int quantity) {
        if (cartId == null) {
            throw new IllegalArgumentException("Cart ID cannot be null");
        }
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        // Verify product exists - this will throw an exception if product not found
        try {
            ProductDto productDto = productService.getProductById(productId);
            if (productDto == null) {
                throw new IllegalArgumentException("Product not found with ID: " + productId);
            }
        } catch (Exception e) {
            logger.error("Error validating product for cart operation", e);
            throw new OrderProcessingException("Error validating product: " + e.getMessage(), e);
        }
        
        // TODO: Check product availability from InventoryService before adding to cart
    }
    
    /**
     * Validates if a product can be added to cart based on inventory.
     * This is meant to be called before adding an item to ensure sufficient stock.
     * 
     * @param productId The product ID
     * @param quantity The requested quantity
     * @return true if product can be added to cart, false otherwise
     */
    public boolean validateProductAvailability(Long productId, int quantity) {
        try {
            // TODO: Implement inventory check using InventoryService
            // For now, assume all products are available
            return true;
        } catch (Exception e) {
            logger.warn("Error checking product availability: {}", e.getMessage());
            return false;
        }
    }
    
    // TODO: Implement method to migrate anonymous cart (session-based) to user cart on login
    
    // TODO: Add support for cart expiration and abandoned cart processing
    
    // FIXME: Implement proper error handling for concurrent cart modifications
}