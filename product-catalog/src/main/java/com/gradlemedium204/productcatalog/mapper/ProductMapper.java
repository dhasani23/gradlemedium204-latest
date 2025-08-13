package com.gradlemedium204.productcatalog.mapper;

import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.dto.ProductDto;
import com.gradlemedium204.productcatalog.dto.ProductCacheDto;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Product entity and ProductDto.
 * 
 * This class provides methods for bidirectional conversion between Product entity objects 
 * and their corresponding DTO representations, as well as handling collections of products.
 * It encapsulates the logic for mapping between different object models to maintain
 * separation between the persistence layer and the service/presentation layers.
 */
public class ProductMapper {
    
    /**
     * Converts a Product entity to a ProductDto
     * 
     * @param product The Product entity to convert
     * @return A new ProductDto populated with values from the entity
     */
    public ProductDto toDto(Product product) {
        if (product == null) {
            return null;
        }
        
        ProductDto dto = new ProductDto();
        
        // Map base properties
        dto.setId(product.getId());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        
        // Map product-specific properties
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setSku(product.getSku());
        dto.setBrand(product.getBrand());
        dto.setWeight(product.getWeight());
        dto.setDimensions(product.getDimensions());
        dto.setStatus(product.getStatus());
        
        // Map category properties if present
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
        }
        
        // Deep copy tags to avoid shared references
        if (product.getTags() != null) {
            dto.setTags(product.getTags().stream()
                       .collect(Collectors.toSet()));
        }
        
        // NOTE: The Product entity doesn't contain currentPrice and availableQuantity
        // These would typically be set by service layer from related entities
        
        return dto;
    }
    
    /**
     * Converts a ProductDto to a Product entity
     * 
     * @param productDto The ProductDto to convert
     * @return A new Product entity populated with values from the DTO
     */
    public Product toEntity(ProductDto productDto) {
        if (productDto == null) {
            return null;
        }
        
        Product product = new Product();
        
        // Map ID (if present)
        if (productDto.getId() != null) {
            product.setId(productDto.getId());
        }
        
        // Map product properties
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setSku(productDto.getSku());
        product.setBrand(productDto.getBrand());
        product.setWeight(productDto.getWeight());
        product.setDimensions(productDto.getDimensions());
        product.setStatus(productDto.getStatus());
        
        // Map tags if present
        if (productDto.getTags() != null) {
            product.setTags(productDto.getTags().stream()
                          .filter(Objects::nonNull)
                          .collect(Collectors.toSet()));
        }
        
        // NOTE: Category needs to be set separately as we only have the ID in the DTO
        // The service layer would typically handle this association
        
        return product;
    }
    
    /**
     * Converts a list of Product entities to a list of ProductDto objects
     * 
     * @param products List of Product entities to convert
     * @return List of converted ProductDto objects
     */
    public List<ProductDto> toDtoList(List<Product> products) {
        if (products == null) {
            return Collections.emptyList();
        }
        
        return products.stream()
                .filter(Objects::nonNull)
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing Product entity with values from a ProductDto
     * 
     * @param productDto The source ProductDto containing updated values
     * @param product The target Product entity to update
     */
    public void updateEntityFromDto(ProductDto productDto, Product product) {
        if (productDto == null || product == null) {
            return;
        }
        
        // Update product properties
        if (productDto.getName() != null) {
            product.setName(productDto.getName());
        }
        
        if (productDto.getDescription() != null) {
            product.setDescription(productDto.getDescription());
        }
        
        if (productDto.getSku() != null) {
            product.setSku(productDto.getSku());
        }
        
        if (productDto.getBrand() != null) {
            product.setBrand(productDto.getBrand());
        }
        
        if (productDto.getWeight() != null) {
            product.setWeight(productDto.getWeight());
        }
        
        if (productDto.getDimensions() != null) {
            product.setDimensions(productDto.getDimensions());
        }
        
        if (productDto.getStatus() != null) {
            product.setStatus(productDto.getStatus());
        }
        
        // Update tags if present in DTO
        if (productDto.getTags() != null) {
            product.setTags(productDto.getTags().stream()
                          .filter(Objects::nonNull)
                          .collect(Collectors.toSet()));
        }
    }
    
    /**
     * Converts a ProductDto to a cacheable representation.
     * This method prepares a DTO for caching by performing any necessary transformations.
     * 
     * @param productDto The ProductDto to prepare for caching
     * @return The ProductCacheDto transformed for caching
     */
    public ProductCacheDto toCacheDto(ProductDto productDto) {
        if (productDto == null) {
            return null;
        }
        
        ProductCacheDto cacheDto = new ProductCacheDto();
        
        // Map base properties
        cacheDto.setId(productDto.getId());
        cacheDto.setCreatedAt(productDto.getCreatedAt());
        cacheDto.setUpdatedAt(productDto.getUpdatedAt());
        
        // Map product-specific properties
        cacheDto.setName(productDto.getName());
        cacheDto.setDescription(productDto.getDescription());
        cacheDto.setSku(productDto.getSku());
        cacheDto.setBrand(productDto.getBrand());
        cacheDto.setWeight(productDto.getWeight());
        cacheDto.setDimensions(productDto.getDimensions());
        cacheDto.setStatus(productDto.getStatus());
        cacheDto.setCategoryId(productDto.getCategoryId());
        cacheDto.setCategoryName(productDto.getCategoryName());
        cacheDto.setCurrentPrice(productDto.getCurrentPrice());
        cacheDto.setAvailableQuantity(productDto.getAvailableQuantity());
        
        // Deep copy tags to avoid shared references
        if (productDto.getTags() != null) {
            cacheDto.setTags(new HashSet<>(productDto.getTags()));
        }
        
        // Set cache timestamp
        cacheDto.updateCacheTimestamp();
        
        return cacheDto;
    }
    
    /**
     * Converts a cached representation back to a standard ProductDto.
     * This method processes a DTO retrieved from cache back to its standard form.
     * 
     * @param cachedDto The cached ProductCacheDto to convert
     * @return The converted ProductDto
     */
    public ProductDto fromCacheDto(ProductCacheDto cachedDto) {
        if (cachedDto == null) {
            return null;
        }
        
        ProductDto dto = new ProductDto();
        
        // Map base properties
        dto.setId(cachedDto.getId());
        dto.setCreatedAt(cachedDto.getCreatedAt());
        dto.setUpdatedAt(cachedDto.getUpdatedAt());
        
        // Map product-specific properties
        dto.setName(cachedDto.getName());
        dto.setDescription(cachedDto.getDescription());
        dto.setSku(cachedDto.getSku());
        dto.setBrand(cachedDto.getBrand());
        dto.setWeight(cachedDto.getWeight());
        dto.setDimensions(cachedDto.getDimensions());
        dto.setStatus(cachedDto.getStatus());
        dto.setCategoryId(cachedDto.getCategoryId());
        dto.setCategoryName(cachedDto.getCategoryName());
        dto.setCurrentPrice(cachedDto.getCurrentPrice());
        dto.setAvailableQuantity(cachedDto.getAvailableQuantity());
        
        // Deep copy tags to avoid shared references
        if (cachedDto.getTags() != null) {
            dto.setTags(new HashSet<>(cachedDto.getTags()));
        }
        
        return dto;
    }
}