package com.gradlemedium204.orderprocessing.mapper;

import com.gradlemedium204.orderprocessing.dto.OrderDto;
import com.gradlemedium204.orderprocessing.dto.OrderItemDto;
import com.gradlemedium204.orderprocessing.entity.Order;
import com.gradlemedium204.orderprocessing.entity.OrderItem;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Order entities and DTOs.
 * This class provides methods for mapping Order entities to DTOs and vice versa.
 */
@Component
public class OrderMapper {

    /**
     * Converts an Order entity to an OrderDto.
     * 
     * @param order The Order entity to convert
     * @return The resulting OrderDto
     */
    public OrderDto toDto(Order order) {
        if (order == null) {
            return null;
        }
        
        OrderDto orderDto = new OrderDto();
        orderDto.setId(order.getId());
        orderDto.setOrderNumber(order.getOrderNumber());
        orderDto.setStatus(order.getStatus());
        orderDto.setTotalAmount(order.getTotalAmount());
        orderDto.setShippingAddress(order.getShippingAddress());
        orderDto.setBillingAddress(order.getBillingAddress());
        orderDto.setOrderDate(order.getOrderDate());
        
        // Set user information if available
        if (order.getUser() != null) {
            orderDto.setUserId(order.getUser().getId());
            orderDto.setUserName(order.getUser().getFullName());
        }
        
        // Map order items
        List<OrderItemDto> orderItemDtos = new ArrayList<>();
        for (OrderItem item : order.getOrderItems()) {
            OrderItemDto itemDto = mapOrderItemToDto(item);
            orderItemDtos.add(itemDto);
        }
        orderDto.setOrderItems(orderItemDtos);
        
        return orderDto;
    }
    
    /**
     * Converts an OrderDto to an Order entity.
     * 
     * @param orderDto The OrderDto to convert
     * @return The resulting Order entity
     */
    public Order toEntity(OrderDto orderDto) {
        if (orderDto == null) {
            return null;
        }
        
        Order order = new Order();
        order.setId(orderDto.getId());
        order.setOrderNumber(orderDto.getOrderNumber());
        order.setStatus(orderDto.getStatus());
        order.setTotalAmount(orderDto.getTotalAmount());
        order.setShippingAddress(orderDto.getShippingAddress());
        order.setBillingAddress(orderDto.getBillingAddress());
        order.setOrderDate(orderDto.getOrderDate());
        
        // Map order items
        if (orderDto.getOrderItems() != null) {
            List<OrderItem> orderItems = orderDto.getOrderItems().stream()
                    .map(this::mapDtoToOrderItem)
                    .collect(Collectors.toList());
            order.setOrderItems(orderItems);
        }
        
        return order;
    }
    
    /**
     * Converts a list of Order entities to a list of OrderDtos.
     * 
     * @param orders The list of Order entities to convert
     * @return The resulting list of OrderDtos
     */
    public List<OrderDto> toDtoList(List<Order> orders) {
        if (orders == null) {
            return new ArrayList<>();
        }
        
        return orders.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of OrderDtos to a list of Order entities.
     * 
     * @param orderDtos The list of OrderDtos to convert
     * @return The resulting list of Order entities
     */
    public List<Order> toEntityList(List<OrderDto> orderDtos) {
        if (orderDtos == null) {
            return new ArrayList<>();
        }
        
        return orderDtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Maps an OrderItem entity to an OrderItemDto.
     * 
     * @param orderItem The OrderItem entity to map
     * @return The resulting OrderItemDto
     */
    private OrderItemDto mapOrderItemToDto(OrderItem orderItem) {
        if (orderItem == null) {
            return null;
        }
        
        OrderItemDto itemDto = new OrderItemDto();
        itemDto.setId(orderItem.getId());
        
        // Map product information if available
        if (orderItem.getProduct() != null) {
            itemDto.setProductId(orderItem.getProduct().getId());
            itemDto.setProductName(orderItem.getProduct().getName());
        }
        
        itemDto.setQuantity(orderItem.getQuantity());
        itemDto.setUnitPrice(orderItem.getUnitPrice());
        itemDto.setTotalPrice(orderItem.getTotalPrice());
        
        return itemDto;
    }
    
    /**
     * Maps an OrderItemDto to an OrderItem entity.
     * 
     * @param itemDto The OrderItemDto to map
     * @return The resulting OrderItem entity
     */
    private OrderItem mapDtoToOrderItem(OrderItemDto itemDto) {
        if (itemDto == null) {
            return null;
        }
        
        OrderItem orderItem = new OrderItem();
        orderItem.setId(itemDto.getId());
        orderItem.setQuantity(itemDto.getQuantity());
        orderItem.setUnitPrice(itemDto.getUnitPrice());
        
        // Note: Product and Order references need to be set separately
        // as they depend on actual entities from repositories
        
        return orderItem;
    }
}