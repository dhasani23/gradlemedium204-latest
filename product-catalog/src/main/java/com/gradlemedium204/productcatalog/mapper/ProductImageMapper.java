package com.gradlemedium204.productcatalog.mapper;

import com.gradlemedium204.productcatalog.model.ProductImage;
import com.gradlemedium204.productcatalog.dto.ProductImageDto;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between ProductImage entity and ProductImageDto.
 */
public class ProductImageMapper {

    /**
     * Convert a ProductImage entity to a ProductImageDto
     * 
     * @param productImage The ProductImage entity to convert
     * @return The converted ProductImageDto
     */
    public ProductImageDto toDto(ProductImage productImage) {
        if (productImage == null) {
            return null;
        }

        ProductImageDto dto = new ProductImageDto();
        
        // Map base properties
        dto.setId(productImage.getId());
        
        // Map product image properties
        if (productImage.getProduct() != null) {
            dto.setProductId(productImage.getProduct().getId());
        }
        dto.setUrl(productImage.getUrl());
        dto.setImageUrl(productImage.getUrl()); // Set both URL fields
        dto.setImageType(productImage.getType());
        dto.setSortOrder(productImage.getSortOrder());
        dto.setAltText(productImage.getAltText());
        dto.setIsPrimary(productImage.getIsPrimary());
        
        return dto;
    }
    
    /**
     * Convert a ProductImageDto to a ProductImage entity
     * 
     * @param dto The ProductImageDto to convert
     * @return The converted ProductImage entity
     */
    public ProductImage toEntity(ProductImageDto dto) {
        if (dto == null) {
            return null;
        }
        
        ProductImage productImage = new ProductImage();
        
        // Map ID if present
        if (dto.getId() != null) {
            productImage.setId(dto.getId());
        }
        
        // Map product image properties
        // Note: Product will need to be set separately as we only have the ID
        productImage.setUrl(dto.getUrl() != null ? dto.getUrl() : dto.getImageUrl());
        productImage.setType(dto.getImageType());
        productImage.setSortOrder(dto.getSortOrder());
        productImage.setAltText(dto.getAltText());
        productImage.setIsPrimary(dto.getIsPrimary());
        
        return productImage;
    }
    
    /**
     * Convert a list of ProductImage entities to a list of ProductImageDto objects
     * 
     * @param images The list of ProductImage entities to convert
     * @return The list of converted ProductImageDto objects
     */
    public List<ProductImageDto> toDtoList(List<ProductImage> images) {
        if (images == null) {
            return Collections.emptyList();
        }
        
        return images.stream()
                .filter(Objects::nonNull)
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Update an existing ProductImage entity with values from a ProductImageDto
     * 
     * @param dto The source ProductImageDto containing updated values
     * @param productImage The target ProductImage entity to update
     */
    public void updateEntityFromDto(ProductImageDto dto, ProductImage productImage) {
        if (dto == null || productImage == null) {
            return;
        }
        
        // Update product image properties
        if (dto.getUrl() != null) {
            productImage.setUrl(dto.getUrl());
        } else if (dto.getImageUrl() != null) {
            productImage.setUrl(dto.getImageUrl());
        }
        
        if (dto.getImageType() != null) {
            productImage.setType(dto.getImageType());
        }
        
        if (dto.getSortOrder() != null) {
            productImage.setSortOrder(dto.getSortOrder());
        }
        
        if (dto.getAltText() != null) {
            productImage.setAltText(dto.getAltText());
        }
        
        if (dto.getIsPrimary() != null) {
            productImage.setIsPrimary(dto.getIsPrimary());
        }
    }
}