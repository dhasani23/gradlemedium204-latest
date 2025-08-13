package com.gradlemedium204.productcatalog.service;

import com.gradlemedium204.productcatalog.dto.ProductDto;
import com.gradlemedium204.productcatalog.mapper.ProductMapper;
import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.repository.ProductCacheRepository;
import com.gradlemedium204.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for product business logic and operations.
 * Handles product creation, updating, retrieval, and deletion operations.
 * Implements caching using ProductCacheRepository for frequently accessed products.
 *
 * @author gradlemedium204
 */
@Service
public class ProductService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    
    private final ProductRepository productRepository;
    private final ProductCacheRepository productCacheRepository;
    private final ProductMapper productMapper;

    /**
     * Constructor for ProductService with required dependencies.
     *
     * @param productRepository Repository for product database operations
     * @param productCacheRepository Repository for product cache operations
     * @param productMapper Mapper for converting between entity and DTO
     */
    @Autowired
    public ProductService(ProductRepository productRepository, 
                         ProductCacheRepository productCacheRepository,
                         ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productCacheRepository = productCacheRepository;
        this.productMapper = productMapper;
    }

    /**
     * Creates a new product.
     * 
     * @param productDto The product data to create
     * @return The created product DTO with generated ID
     * @throws IllegalArgumentException if product data is invalid
     */
    @Transactional
    public ProductDto createProduct(ProductDto productDto) {
        if (productDto == null) {
            throw new IllegalArgumentException("Product data cannot be null");
        }

        // Check if product with the same SKU already exists
        if (productDto.getSku() != null && productRepository.findBySku(productDto.getSku()).isPresent()) {
            throw new IllegalArgumentException("Product with SKU " + productDto.getSku() + " already exists");
        }

        // Convert DTO to entity, save, and convert back to DTO
        Product product = productMapper.toEntity(productDto);
        Product savedProduct = productRepository.save(product);
        logger.info("Created new product with ID: {}", savedProduct.getId());
        
        return productMapper.toDto(savedProduct);
    }

    /**
     * Updates an existing product.
     * 
     * @param id The ID of the product to update
     * @param productDto The updated product data
     * @return The updated product DTO
     * @throws IllegalArgumentException if product is not found or data is invalid
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        if (id == null || productDto == null) {
            throw new IllegalArgumentException("Product ID and data cannot be null");
        }

        // Find existing product
        Product existingProduct = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + id));

        // Check SKU uniqueness if changed
        if (productDto.getSku() != null && !productDto.getSku().equals(existingProduct.getSku())) {
            Optional<Product> productWithSameSku = productRepository.findBySku(productDto.getSku());
            if (productWithSameSku.isPresent() && !productWithSameSku.get().getId().equals(id)) {
                throw new IllegalArgumentException("Another product with SKU " + productDto.getSku() + " already exists");
            }
        }

        // Update entity from DTO (preserve ID)
        Product updatedProduct = productMapper.toEntity(productDto);
        updatedProduct.setId(id);
        
        // Save and convert back to DTO
        Product savedProduct = productRepository.save(updatedProduct);
        
        // Clear cache for this product
        try {
            productCacheRepository.deleteById(id);
        } catch (Exception e) {
            // Log error but don't fail the operation as cache is non-critical
            logger.warn("Failed to clear product cache for ID {}: {}", id, e.getMessage());
        }
        
        logger.info("Updated product with ID: {}", id);
        return productMapper.toDto(savedProduct);
    }

    /**
     * Retrieves a product by its ID with caching.
     * Checks the cache first before querying the database.
     * 
     * @param id The ID of the product to retrieve
     * @return The product DTO
     * @throws IllegalArgumentException if product is not found
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "products", key = "#id")
    public ProductDto getProductById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }

        // Try to get from cache first
        try {
            ProductDto cachedProduct = productCacheRepository.findById(id)
                .map(productMapper::fromCacheDto)
                .orElse(null);
            
            if (cachedProduct != null) {
                logger.debug("Product with ID {} retrieved from cache", id);
                return cachedProduct;
            }
        } catch (Exception e) {
            // Log error but continue to get from database
            logger.warn("Failed to retrieve product from cache: {}", e.getMessage());
        }

        // Get from database if not in cache
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + id));
        
        ProductDto productDto = productMapper.toDto(product);
        
        // Store in cache for future requests
        try {
            productCacheRepository.save(productMapper.toCacheDto(productDto));
        } catch (Exception e) {
            // Log error but don't fail the operation
            logger.warn("Failed to cache product with ID {}: {}", id, e.getMessage());
        }
        
        return productDto;
    }

    /**
     * Deletes a product and clears its cache.
     * 
     * @param id The ID of the product to delete
     * @throws IllegalArgumentException if product is not found
     */
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public void deleteProduct(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }

        // Check if product exists
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with ID: " + id);
        }

        // Delete from database
        productRepository.deleteById(id);
        
        // Clear cache
        try {
            productCacheRepository.deleteById(id);
        } catch (Exception e) {
            // Log error but don't fail the operation
            logger.warn("Failed to clear product cache for ID {}: {}", id, e.getMessage());
        }
        
        logger.info("Deleted product with ID: {}", id);
    }

    /**
     * Retrieves all products.
     * 
     * @return List of all product DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
            .map(productMapper::toDto)
            .collect(Collectors.toList());
    }

    /**
     * Retrieves a product by its SKU.
     * 
     * @param sku The SKU of the product to retrieve
     * @return The product DTO
     * @throws IllegalArgumentException if product is not found
     */
    @Transactional(readOnly = true)
    public ProductDto getProductsBySku(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU cannot be null or empty");
        }

        Product product = productRepository.findBySku(sku)
            .orElseThrow(() -> new IllegalArgumentException("Product not found with SKU: " + sku));
        
        return productMapper.toDto(product);
    }
    
    // TODO: Add methods to search products by category, price range, etc.
    
    // TODO: Implement method to handle bulk product updates
    
    // FIXME: Optimize caching strategy for high-traffic scenarios
}