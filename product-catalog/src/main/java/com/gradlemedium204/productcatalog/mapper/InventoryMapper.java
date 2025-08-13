package com.gradlemedium204.productcatalog.mapper;

import com.gradlemedium204.productcatalog.model.Inventory;
import com.gradlemedium204.productcatalog.dto.InventoryDto;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Inventory entity and InventoryDto.
 */
public class InventoryMapper {

    /**
     * Convert an Inventory entity to an InventoryDto
     * 
     * @param inventory The Inventory entity to convert
     * @return The converted InventoryDto
     */
    public InventoryDto toDto(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        InventoryDto dto = new InventoryDto();
        
        // Map base properties
        dto.setId(inventory.getId());
        
        // Map inventory properties
        if (inventory.getProduct() != null) {
            dto.setProductId(inventory.getProduct().getId());
            
            // Set product name and SKU if product is available
            dto.setProductName(inventory.getProduct().getName());
            dto.setProductSku(inventory.getProduct().getSku());
        }
        
        dto.setQuantity(inventory.getQuantity());
        dto.setReservedQuantity(inventory.getReservedQuantity());
        dto.setReorderLevel(inventory.getReorderLevel());
        dto.setMaxStockLevel(inventory.getMaxStockLevel());
        dto.setWarehouseLocation(inventory.getWarehouseLocation());
        dto.setLastRestockDate(inventory.getLastRestockDate());
        
        return dto;
    }
    
    /**
     * Convert an InventoryDto to an Inventory entity
     * 
     * @param dto The InventoryDto to convert
     * @return The converted Inventory entity
     */
    public Inventory toEntity(InventoryDto dto) {
        if (dto == null) {
            return null;
        }
        
        Inventory inventory = new Inventory();
        
        // Map ID if present
        if (dto.getId() != null) {
            inventory.setId(dto.getId());
        }
        
        // Map inventory properties
        // Note: Product will need to be set separately as we only have the ID
        inventory.setQuantity(dto.getQuantity());
        inventory.setReservedQuantity(dto.getReservedQuantity());
        inventory.setReorderLevel(dto.getReorderLevel());
        inventory.setMaxStockLevel(dto.getMaxStockLevel());
        inventory.setWarehouseLocation(dto.getWarehouseLocation());
        inventory.setLastRestockDate(dto.getLastRestockDate());
        
        return inventory;
    }
    
    /**
     * Convert a list of Inventory entities to a list of InventoryDto objects
     * 
     * @param inventoryList The list of Inventory entities to convert
     * @return The list of converted InventoryDto objects
     */
    public List<InventoryDto> toDtoList(List<Inventory> inventoryList) {
        if (inventoryList == null) {
            return Collections.emptyList();
        }
        
        return inventoryList.stream()
                .filter(Objects::nonNull)
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Update an existing Inventory entity with values from an InventoryDto
     * 
     * @param dto The source InventoryDto containing updated values
     * @param inventory The target Inventory entity to update
     */
    public void updateEntityFromDto(InventoryDto dto, Inventory inventory) {
        if (dto == null || inventory == null) {
            return;
        }
        
        // Update inventory properties
        if (dto.getQuantity() != null) {
            inventory.setQuantity(dto.getQuantity());
        }
        
        if (dto.getReservedQuantity() != null) {
            inventory.setReservedQuantity(dto.getReservedQuantity());
        }
        
        if (dto.getReorderLevel() != null) {
            inventory.setReorderLevel(dto.getReorderLevel());
        }
        
        if (dto.getMaxStockLevel() != null) {
            inventory.setMaxStockLevel(dto.getMaxStockLevel());
        }
        
        if (dto.getWarehouseLocation() != null) {
            inventory.setWarehouseLocation(dto.getWarehouseLocation());
        }
        
        if (dto.getLastRestockDate() != null) {
            inventory.setLastRestockDate(dto.getLastRestockDate());
        }
    }
}