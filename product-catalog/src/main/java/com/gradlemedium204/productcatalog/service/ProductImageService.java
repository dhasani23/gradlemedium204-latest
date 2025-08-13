package com.gradlemedium204.productcatalog.service;

import com.gradlemedium204.productcatalog.dto.ProductImageDto;
import com.gradlemedium204.productcatalog.mapper.ProductImageMapper;
import com.gradlemedium204.productcatalog.mapper.ProductImageMapperAdapter;
import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.model.ProductImage;
import com.gradlemedium204.productcatalog.repository.ProductImageRepository;
import com.gradlemedium204.productcatalog.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for product image management and processing.
 * This class provides business logic for operations related to product images,
 * including adding, updating, retrieving, and deleting images, as well as
 * managing the primary image for products.
 */
@Service
public class ProductImageService {
    
    private final ProductImageRepository productImageRepository;
    private final ProductImageMapperAdapter productImageMapperAdapter;
    private final ProductRepository productRepository;
    
    /**
     * Constructor with required dependencies
     *
     * @param productImageRepository Repository for product image data access
     * @param productImageMapperAdapter Adapter for product image entity to DTO conversion
     * @param productRepository Repository for product data access
     */
    @Autowired
    public ProductImageService(
            ProductImageRepository productImageRepository,
            ProductImageMapperAdapter productImageMapperAdapter,
            ProductRepository productRepository) {
        this.productImageRepository = productImageRepository;
        this.productImageMapperAdapter = productImageMapperAdapter;
        this.productRepository = productRepository;
    }
    
    /**
     * Add image to product
     *
     * @param productId ID of the product to add image to
     * @param imageDto DTO containing image data
     * @return ProductImageDto containing the saved image data
     * @throws EntityNotFoundException if product with given ID is not found
     */
    @Transactional
    public ProductImageDto addProductImage(Long productId, ProductImageDto imageDto) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));
        
        // Set product ID in DTO
        imageDto.setProductId(productId);
        
        // Handle primary image logic
        if (Boolean.TRUE.equals(imageDto.getIsPrimary())) {
            resetPrimaryImages(product);
        }
        
        // Convert DTO to entity and save
        ProductImage entity = productImageMapperAdapter.convertToEntity(imageDto);
        entity.setProduct(product);
        
        // Ensure sort order is set if not provided
        if (entity.getSortOrder() == null) {
            entity.setSortOrder(999); // Default sort order
        }
        
        // Save the entity and convert back to DTO
        ProductImage savedEntity = productImageRepository.save(entity);
        return productImageMapperAdapter.convertToDto(savedEntity);
    }
    
    /**
     * Update product image
     *
     * @param id ID of the image to update
     * @param imageDto DTO containing updated image data
     * @return ProductImageDto containing the updated image data
     * @throws EntityNotFoundException if image with given ID is not found
     */
    @Transactional
    public ProductImageDto updateProductImage(Long id, ProductImageDto imageDto) {
        ProductImage existingImage = productImageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Product image not found with ID: " + id));
        
        // Handle primary image logic
        if (Boolean.TRUE.equals(imageDto.getIsPrimary()) && !existingImage.isPrimary()) {
            resetPrimaryImages(existingImage.getProduct());
        }
        
        // Update entity fields from DTO
        if (imageDto.getUrl() != null) {
            existingImage.setUrl(imageDto.getUrl());
        }
        if (imageDto.getImageType() != null) {
            existingImage.setType(imageDto.getImageType());
        }
        if (imageDto.getSortOrder() != null) {
            existingImage.setSortOrder(imageDto.getSortOrder());
        }
        if (imageDto.getAltText() != null) {
            existingImage.setAltText(imageDto.getAltText());
        }
        if (imageDto.getIsPrimary() != null) {
            existingImage.setIsPrimary(imageDto.getIsPrimary());
        }
        
        // Save the updated entity and convert back to DTO
        ProductImage savedEntity = productImageRepository.save(existingImage);
        return productImageMapperAdapter.convertToDto(savedEntity);
    }
    
    /**
     * Get all images for product
     *
     * @param productId ID of the product to get images for
     * @return List of ProductImageDto objects for the product
     * @throws EntityNotFoundException if product with given ID is not found
     */
    @Transactional(readOnly = true)
    public List<ProductImageDto> getProductImages(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));
        
        List<ProductImage> images = productImageRepository.findByProduct(product);
        return images.stream()
                .map(productImageMapperAdapter::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Get primary image for product
     *
     * @param productId ID of the product to get primary image for
     * @return ProductImageDto containing primary image data, or null if no primary image is set
     * @throws EntityNotFoundException if product with given ID is not found
     */
    @Transactional(readOnly = true)
    public ProductImageDto getPrimaryImage(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));
        
        Optional<ProductImage> primaryImage = productImageRepository.findByProductAndIsPrimaryTrue(product);
        return primaryImage.map(productImageMapperAdapter::convertToDto).orElse(null);
    }
    
    /**
     * Delete product image
     *
     * @param id ID of the image to delete
     * @throws EntityNotFoundException if image with given ID is not found
     */
    @Transactional
    public void deleteProductImage(Long id) {
        if (!productImageRepository.existsById(id)) {
            throw new EntityNotFoundException("Product image not found with ID: " + id);
        }
        
        // TODO: Add logic to delete the actual image file if stored on a file system or cloud storage
        
        productImageRepository.deleteById(id);
    }
    
    /**
     * Set primary image for product
     *
     * @param productId ID of the product to set primary image for
     * @param imageId ID of the image to set as primary
     * @throws EntityNotFoundException if product or image with given IDs are not found
     */
    @Transactional
    public void setPrimaryImage(Long productId, Long imageId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found with ID: " + productId));
        
        ProductImage newPrimaryImage = productImageRepository.findById(imageId)
                .orElseThrow(() -> new EntityNotFoundException("Product image not found with ID: " + imageId));
        
        // Verify the image belongs to the product
        if (!newPrimaryImage.getProduct().getId().equals(productId)) {
            throw new IllegalArgumentException("Image with ID " + imageId + 
                    " does not belong to product with ID " + productId);
        }
        
        // Reset any existing primary images
        resetPrimaryImages(product);
        
        // Set the new primary image
        newPrimaryImage.setPrimary(true);
        productImageRepository.save(newPrimaryImage);
    }
    
    /**
     * Helper method to reset all primary images for a product
     * 
     * @param product the product to reset primary images for
     */
    private void resetPrimaryImages(Product product) {
        Optional<ProductImage> currentPrimary = productImageRepository.findByProductAndIsPrimaryTrue(product);
        currentPrimary.ifPresent(image -> {
            image.setPrimary(false);
            productImageRepository.save(image);
        });
    }
    
    /**
     * Helper method to validate image URLs
     * 
     * @param url the URL to validate
     * @return true if the URL is valid, false otherwise
     */
    private boolean isValidImageUrl(String url) {
        // FIXME: Implement proper URL validation with pattern matching or HTTP head request
        return url != null && !url.isEmpty() && (
               url.startsWith("http://") || 
               url.startsWith("https://") || 
               url.startsWith("/assets/"));
    }
    
    /**
     * TODO: Add methods for image processing like resizing, cropping, and optimizing
     */
    
    /**
     * TODO: Add support for bulk image operations
     */
    
    /**
     * TODO: Implement image validation to prevent storing invalid image URLs
     */
}