package com.gradlemedium204.productcatalog.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for Product information.
 * This class is used to transfer product data between the service layer and clients.
 */
public class ProductDto {
    
    private Long id;
    private String name;
    private String description;
    private String sku;
    private Long categoryId;
    private String categoryName;
    private String brand;
    private Double weight;
    private String dimensions;
    private BigDecimal price;
    private String status;
    private Set<String> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BigDecimal currentPrice;
    private Integer availableQuantity;
    
    /**
     * Default constructor
     */
    public ProductDto() {
        this.tags = new HashSet<>();
    }
    
    /**
     * Constructor with essential fields
     * 
     * @param id Product ID
     * @param name Product name
     * @param sku Stock keeping unit
     */
    public ProductDto(Long id, String name, String sku) {
        this();
        this.id = id;
        this.name = name;
        this.sku = sku;
    }
    
    /**
     * Get the product ID
     * 
     * @return The product ID
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the product ID
     * 
     * @param id The product ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get the product name
     * 
     * @return The product name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Set the product name
     * 
     * @param name The product name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get the product description
     * 
     * @return The product description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Set the product description
     * 
     * @param description The product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Get the stock keeping unit
     * 
     * @return The SKU
     */
    public String getSku() {
        return sku;
    }
    
    /**
     * Set the stock keeping unit
     * 
     * @param sku The SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }
    
    /**
     * Get the category ID
     * 
     * @return The category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }
    
    /**
     * Set the category ID
     * 
     * @param categoryId The category ID to set
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
    
    /**
     * Get the category name
     * 
     * @return The category name
     */
    public String getCategoryName() {
        return categoryName;
    }
    
    /**
     * Set the category name
     * 
     * @param categoryName The category name to set
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }
    
    /**
     * Get the product brand
     * 
     * @return The brand
     */
    public String getBrand() {
        return brand;
    }
    
    /**
     * Set the product brand
     * 
     * @param brand The brand to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    /**
     * Get the product weight
     * 
     * @return The weight
     */
    public Double getWeight() {
        return weight;
    }
    
    /**
     * Set the product weight
     * 
     * @param weight The weight to set
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }
    
    /**
     * Get the product dimensions
     * 
     * @return The dimensions
     */
    public String getDimensions() {
        return dimensions;
    }
    
    /**
     * Set the product dimensions
     * 
     * @param dimensions The dimensions to set
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }
    
    /**
     * Get the product price
     * 
     * @return The price
     */
    public BigDecimal getPrice() {
        return price;
    }
    
    /**
     * Set the product price
     * 
     * @param price The price to set
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    /**
     * Get the product status
     * 
     * @return The status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Set the product status
     * 
     * @param status The status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Get the product tags
     * 
     * @return The tags
     */
    public Set<String> getTags() {
        return tags;
    }
    
    /**
     * Set the product tags
     * 
     * @param tags The tags to set
     */
    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
    
    /**
     * Get the created at timestamp
     * 
     * @return The created at timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Set the created at timestamp
     * 
     * @param createdAt The created at timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Get the updated at timestamp
     * 
     * @return The updated at timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Set the updated at timestamp
     * 
     * @param updatedAt The updated at timestamp to set
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    /**
     * Get the current price
     * 
     * @return The current price
     */
    public BigDecimal getCurrentPrice() {
        return currentPrice != null ? currentPrice : price;
    }
    
    /**
     * Set the current price
     * 
     * @param currentPrice The current price to set
     */
    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }
    
    /**
     * Get the available quantity
     * 
     * @return The available quantity
     */
    public Integer getAvailableQuantity() {
        return availableQuantity;
    }
    
    /**
     * Set the available quantity
     * 
     * @param availableQuantity The available quantity to set
     */
    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }
    
    /**
     * Add a tag to the product
     * 
     * @param tag The tag to add
     * @return true if the tag was added, false otherwise
     */
    public boolean addTag(String tag) {
        return tags.add(tag);
    }
    
    /**
     * Remove a tag from the product
     * 
     * @param tag The tag to remove
     * @return true if the tag was removed, false otherwise
     */
    public boolean removeTag(String tag) {
        return tags.remove(tag);
    }
    
    /**
     * Check if the product is active
     * 
     * @return true if the product status is "ACTIVE", false otherwise
     */
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
    
    @Override
    public String toString() {
        return "ProductDto{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", brand='" + brand + '\'' +
                ", price=" + price +
                ", status='" + status + '\'' +
                '}';
    }
}