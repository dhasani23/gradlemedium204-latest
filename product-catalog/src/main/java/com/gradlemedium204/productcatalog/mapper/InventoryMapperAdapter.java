package com.gradlemedium204.productcatalog.mapper;

import com.gradlemedium204.productcatalog.dto.InventoryDto;
import com.gradlemedium204.productcatalog.model.Inventory;
import org.springframework.stereotype.Component;

/**
 * Adapter class for InventoryMapper that explicitly handles the conversion
 * between Inventory entities and InventoryDto objects.
 */
@Component
public class InventoryMapperAdapter {

    private final InventoryMapper mapper;

    /**
     * Constructor with required dependencies
     *
     * @param mapper The InventoryMapper to use for conversions
     */
    public InventoryMapperAdapter(InventoryMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Convert an Inventory entity to an InventoryDto
     *
     * @param entity The Inventory entity to convert
     * @return The converted InventoryDto
     */
    public InventoryDto convertToDto(Inventory entity) {
        return mapper.toDto(entity);
    }

    /**
     * Convert an InventoryDto to an Inventory entity
     *
     * @param dto The InventoryDto to convert
     * @return The converted Inventory entity
     */
    public Inventory convertToEntity(InventoryDto dto) {
        return mapper.toEntity(dto);
    }
}