package com.gradlemedium204.orderprocessing.mapper;

import com.gradlemedium204.orderprocessing.dto.CartDto;
import com.gradlemedium204.orderprocessing.dto.CartItemDto;
import com.gradlemedium204.orderprocessing.entity.Cart;
import com.gradlemedium204.orderprocessing.entity.CartItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Cart entities and DTOs.
 * This class provides methods to convert Cart entities to CartDTOs and vice versa,
 * handling the conversion of nested CartItem objects as well.
 *
 * @author gradlemedium204
 * @version 1.0
 */
public class CartMapper {

    /**
     * Converts a Cart entity to a CartDto.
     * This method handles mapping all fields from the entity to the DTO including
     * related cart items.
     *
     * @param cart The Cart entity to be converted
     * @return The converted CartDto, or null if the input is null
     */
    public CartDto toDto(Cart cart) {
        if (cart == null) {
            return null;
        }

        CartDto cartDto = new CartDto();
        cartDto.setCartId(cart.getId());
        cartDto.setUserId(cart.getUser() != null ? cart.getUser().getId() : null);
        cartDto.setSessionId(cart.getSessionId());
        cartDto.setLastModified(cart.getLastModified());
        cartDto.setTotalAmount(cart.getTotalAmount());

        // Convert cart items
        List<CartItemDto> cartItemDtos = new ArrayList<>();
        if (cart.getCartItems() != null) {
            for (CartItem cartItem : cart.getCartItems()) {
                CartItemDto cartItemDto = new CartItemDto();
                cartItemDto.setCartItemId(cartItem.getId());
                cartItemDto.setProductId(cartItem.getProduct() != null ? cartItem.getProduct().getId() : null);
                cartItemDto.setProductName(cartItem.getProduct() != null ? cartItem.getProduct().getName() : null);
                cartItemDto.setQuantity(cartItem.getQuantity());
                cartItemDto.setUnitPrice(cartItem.getProduct() != null ? cartItem.getProduct().getPrice() : null);
                cartItemDto.setSubtotal(cartItem.getSubtotal());
                
                cartItemDtos.add(cartItemDto);
            }
        }
        cartDto.setCartItems(cartItemDtos);

        return cartDto;
    }

    /**
     * Converts a CartDto to a Cart entity.
     * This method maps DTO fields to the entity but doesn't handle relationships that need
     * to be loaded from a database (such as User and Product references).
     * These relationships should be handled by the service layer.
     *
     * @param cartDto The CartDto to be converted
     * @return The converted Cart entity, or null if the input is null
     */
    public Cart toEntity(CartDto cartDto) {
        if (cartDto == null) {
            return null;
        }

        Cart cart = new Cart();
        
        // Map basic properties
        cart.setId(cartDto.getCartId());
        cart.setSessionId(cartDto.getSessionId());
        cart.setLastModified(cartDto.getLastModified());
        cart.setTotalAmount(cartDto.getTotalAmount());
        
        // User and CartItems must be set separately as they are entity relationships
        // that need to be loaded from the database
        
        // TODO: Map User relationship in service layer using userId
        // TODO: Map CartItem relationships in service layer

        return cart;
    }

    /**
     * Converts a list of Cart entities to a list of CartDtos.
     * This method preserves the order of the input list.
     *
     * @param carts The list of Cart entities to be converted
     * @return The list of converted CartDtos, or an empty list if the input is null
     */
    public List<CartDto> toDtoList(List<Cart> carts) {
        if (carts == null) {
            return Collections.emptyList();
        }
        
        return carts.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Updates an existing Cart entity with data from a CartDto.
     * This method is useful for partial updates where you don't want to create
     * a new entity instance.
     * 
     * @param cart The Cart entity to update
     * @param cartDto The CartDto containing the new data
     * @return The updated Cart entity
     */
    public Cart updateEntityFromDto(Cart cart, CartDto cartDto) {
        if (cart == null || cartDto == null) {
            return cart;
        }
        
        // Only update fields that can be directly mapped
        // Don't update ID as it's the primary key
        cart.setSessionId(cartDto.getSessionId());
        cart.setLastModified(cartDto.getLastModified());
        cart.setTotalAmount(cartDto.getTotalAmount());
        
        // Note: User and CartItems relationships should be handled separately
        // in the service layer
        
        return cart;
    }
    
    /**
     * Updates an existing CartDto with data from a Cart entity.
     * This method is useful when you need to refresh a DTO with the latest entity data.
     * 
     * @param cartDto The CartDto to update
     * @param cart The Cart entity containing the latest data
     * @return The updated CartDto
     */
    public CartDto updateDtoFromEntity(CartDto cartDto, Cart cart) {
        if (cartDto == null || cart == null) {
            return cartDto;
        }
        
        cartDto.setCartId(cart.getId());
        cartDto.setUserId(cart.getUser() != null ? cart.getUser().getId() : null);
        cartDto.setSessionId(cart.getSessionId());
        cartDto.setLastModified(cart.getLastModified());
        cartDto.setTotalAmount(cart.getTotalAmount());
        
        // Handle cart items update
        // FIXME: This approach replaces all items and doesn't preserve existing item references
        List<CartItemDto> updatedItems = new ArrayList<>();
        if (cart.getCartItems() != null) {
            for (CartItem item : cart.getCartItems()) {
                CartItemDto itemDto = new CartItemDto();
                itemDto.setCartItemId(item.getId());
                itemDto.setProductId(item.getProduct() != null ? item.getProduct().getId() : null);
                itemDto.setProductName(item.getProduct() != null ? item.getProduct().getName() : null);
                itemDto.setQuantity(item.getQuantity());
                itemDto.setUnitPrice(item.getProduct() != null ? item.getProduct().getPrice() : null);
                itemDto.setSubtotal(item.getSubtotal());
                
                updatedItems.add(itemDto);
            }
        }
        cartDto.setCartItems(updatedItems);
        
        return cartDto;
    }
}