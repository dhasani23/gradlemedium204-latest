package com.gradlemedium204.productcatalog.dto;

import com.gradlemedium204.common.dto.BaseDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * Data transfer object for product cache data.
 * This class is used for storing product data in cache.
 */
public class ProductCacheDto extends BaseDto {

    private static final long serialVersionUID = 1L;

    /**
     * Product name
     */
    private String name;

    /**
     * Product description
     */
    private String description;

    /**
     * Stock Keeping Unit - a unique identifier for the product
     */
    private String sku;

    /**
     * Product brand name
     */
    private String brand;

    /**
     * Product weight in grams
     */
    private Double weight;

    /**
     * Product dimensions in format "LxWxH" in cm
     */
    private String dimensions;

    /**
     * Product status (e.g., "ACTIVE", "DISCONTINUED")
     */
    private String status;

    /**
     * Category identifier
     */
    private Long categoryId;

    /**
     * Category name
     */
    private String categoryName;

    /**
     * Current price
     */
    private BigDecimal currentPrice;

    /**
     * Available quantity
     */
    private Integer availableQuantity;

    /**
     * Collection of tags associated with the product
     */
    private Set<String> tags;

    /**
     * Cache timestamp for invalidation
     */
    private LocalDateTime cacheTimestamp;

    /**
     * Product ID (alias for getId)
     */
    private Long productId;
    
    /**
     * Product price (alias for currentPrice)
     */
    private Double price;
    
    /**
     * Popularity score for sorting/ranking
     */
    private Integer popularityScore;
    
    /**
     * Last accessed time
     */
    private Date lastAccessedTime;

    /**
     * Default constructor
     */
    public ProductCacheDto() {
        this.tags = new HashSet<>();
        this.cacheTimestamp = LocalDateTime.now();
        this.lastAccessedTime = new Date();
        this.popularityScore = 0;
    }

    /**
     * Constructor with id
     * @param id The product identifier
     */
    public ProductCacheDto(Long id) {
        super(id);
        this.productId = id; // Set productId to match id
        this.tags = new HashSet<>();
        this.cacheTimestamp = LocalDateTime.now();
        this.lastAccessedTime = new Date();
        this.popularityScore = 0;
    }

    /**
     * Get product name
     * @return The product name
     */
    public String getName() {
        return name;
    }

    /**
     * Set product name
     * @param name The product name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get product description
     * @return The product description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set product description
     * @param description The product description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get product SKU
     * @return The product SKU
     */
    public String getSku() {
        return sku;
    }

    /**
     * Set product SKU
     * @param sku The product SKU
     */
    public void setSku(String sku) {
        this.sku = sku;
    }

    /**
     * Get product brand
     * @return The product brand
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Set product brand
     * @param brand The product brand
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Get product weight
     * @return The product weight
     */
    public Double getWeight() {
        return weight;
    }

    /**
     * Set product weight
     * @param weight The product weight
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }

    /**
     * Get product dimensions
     * @return The product dimensions
     */
    public String getDimensions() {
        return dimensions;
    }

    /**
     * Set product dimensions
     * @param dimensions The product dimensions
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }

    /**
     * Get product status
     * @return The product status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Set product status
     * @param status The product status
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Get category id
     * @return The category id
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Set category id
     * @param categoryId The category id
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Get category name
     * @return The category name
     */
    public String getCategoryName() {
        return categoryName;
    }

    /**
     * Set category name
     * @param categoryName The category name
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Get current price
     * @return The current price
     */
    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    /**
     * Set current price
     * @param currentPrice The current price
     */
    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
        if (currentPrice != null) {
            this.price = currentPrice.doubleValue();
        }
    }

    /**
     * Get available quantity
     * @return The available quantity
     */
    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    /**
     * Set available quantity
     * @param availableQuantity The available quantity
     */
    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    /**
     * Get product tags
     * @return The set of product tags
     */
    public Set<String> getTags() {
        return tags;
    }

    /**
     * Set product tags
     * @param tags The set of product tags
     */
    public void setTags(Set<String> tags) {
        this.tags = tags != null ? tags : new HashSet<>();
    }

    /**
     * Get cache timestamp
     * @return The cache timestamp
     */
    public LocalDateTime getCacheTimestamp() {
        return cacheTimestamp;
    }

    /**
     * Set cache timestamp
     * @param cacheTimestamp The cache timestamp
     */
    public void setCacheTimestamp(LocalDateTime cacheTimestamp) {
        this.cacheTimestamp = cacheTimestamp;
    }

    /**
     * Get product ID (alias for getId)
     * @return The product ID
     */
    public Long getProductId() {
        return productId != null ? productId : getId();
    }

    /**
     * Set product ID
     * @param productId The product ID
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get price (alias for getCurrentPrice)
     * @return The price as a double
     */
    public Double getPrice() {
        if (price != null) {
            return price;
        }
        return currentPrice != null ? currentPrice.doubleValue() : null;
    }

    /**
     * Set price
     * @param price The price
     */
    public void setPrice(Double price) {
        this.price = price;
        if (price != null && (currentPrice == null || currentPrice.doubleValue() != price)) {
            this.currentPrice = BigDecimal.valueOf(price);
        }
    }

    /**
     * Get popularity score
     * @return The popularity score
     */
    public Integer getPopularityScore() {
        return popularityScore;
    }

    /**
     * Set popularity score
     * @param popularityScore The popularity score
     */
    public void setPopularityScore(Integer popularityScore) {
        this.popularityScore = popularityScore;
    }

    /**
     * Get last accessed time
     * @return The last accessed time
     */
    public Date getLastAccessedTime() {
        return lastAccessedTime;
    }

    /**
     * Set last accessed time
     * @param lastAccessedTime The last accessed time
     */
    public void setLastAccessedTime(Date lastAccessedTime) {
        this.lastAccessedTime = lastAccessedTime;
    }

    /**
     * Update the cache timestamp to the current time
     */
    public void updateCacheTimestamp() {
        this.cacheTimestamp = LocalDateTime.now();
        this.lastAccessedTime = new Date();
    }

    /**
     * Check if the cache is stale based on a provided TTL (time to live) in seconds
     * @param ttlSeconds The TTL in seconds
     * @return True if the cache is stale, false otherwise
     */
    public boolean isStale(long ttlSeconds) {
        if (cacheTimestamp == null) {
            return true;
        }
        LocalDateTime expiryTime = cacheTimestamp.plusSeconds(ttlSeconds);
        return LocalDateTime.now().isAfter(expiryTime);
    }
}