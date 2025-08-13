package com.gradlemedium204.productcatalog.util;

import com.gradlemedium204.productcatalog.dto.InventoryDto;
import com.gradlemedium204.productcatalog.dto.ProductImageDto;
import com.gradlemedium204.productcatalog.mapper.InventoryMapper;
import com.gradlemedium204.productcatalog.mapper.ProductImageMapper;
import com.gradlemedium204.productcatalog.model.Inventory;
import com.gradlemedium204.productcatalog.model.ProductImage;

/**
 * Helper class for conversions between entities and DTOs.
 * This class provides static methods to convert entities to DTOs and vice versa.
 */
public class ConversionHelper {

    private static final InventoryMapper inventoryMapper = new InventoryMapper();
    private static final ProductImageMapper productImageMapper = new ProductImageMapper();
    
    /**
     * Convert Inventory entity to InventoryDto
     * 
     * @param inventory The inventory entity
     * @return The inventory DTO
     */
    public static InventoryDto toInventoryDto(Inventory inventory) {
        return inventoryMapper.toDto(inventory);
    }
    
    /**
     * Convert InventoryDto to Inventory entity
     * 
     * @param dto The inventory DTO
     * @return The inventory entity
     */
    public static Inventory toInventoryEntity(InventoryDto dto) {
        return inventoryMapper.toEntity(dto);
    }
    
    /**
     * Convert ProductImage entity to ProductImageDto
     * 
     * @param productImage The product image entity
     * @return The product image DTO
     */
    public static ProductImageDto toProductImageDto(ProductImage productImage) {
        return productImageMapper.toDto(productImage);
    }
    
    /**
     * Convert ProductImageDto to ProductImage entity
     * 
     * @param dto The product image DTO
     * @return The product image entity
     */
    public static ProductImage toProductImageEntity(ProductImageDto dto) {
        return productImageMapper.toEntity(dto);
    }
}