package com.gradlemedium204.productcatalog.model;

import com.gradlemedium204.common.entity.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Main product entity representing a product in the catalog with all product attributes.
 * This class extends BaseEntity to inherit common fields like id, createdAt, and updatedAt.
 */
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;
    
    @Column(length = 2000)
    private String description;
    
    @Column(nullable = false, unique = true, length = 50)
    private String sku;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
    
    @Column(length = 100)
    private String brand;
    
    @Column(precision = 10, scale = 3)
    private Double weight;
    
    @Column(length = 100)
    private String dimensions;
    
    @Column(length = 20)
    private String status;
    
    @ElementCollection
    @CollectionTable(name = "product_tags", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();
    
    /**
     * Default constructor required by JPA
     */
    public Product() {
    }
    
    /**
     * Constructor with required fields
     * 
     * @param name Product name
     * @param sku Stock keeping unit identifier
     */
    public Product(String name, String sku) {
        this.name = name;
        this.sku = sku;
        this.status = "ACTIVE";
    }
    
    /**
     * Get product ID
     * 
     * @return the product ID
     */
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Set product ID
     * 
     * @param id the product ID to set
     */
    public void setId(Long id) {
        super.setId(id);
    }
    
    /**
     * Get product name
     * 
     * @return the product name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Set product name
     * 
     * @param name the product name to set
     */
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Get product description
     * 
     * @return the product description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Set product description
     * 
     * @param description the product description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Get stock keeping unit identifier
     * 
     * @return the SKU
     */
    public String getSku() {
        return sku;
    }
    
    /**
     * Set stock keeping unit identifier
     * 
     * @param sku the SKU to set
     */
    public void setSku(String sku) {
        this.sku = sku;
    }
    
    /**
     * Get product category
     * 
     * @return the category
     */
    public Category getCategory() {
        return category;
    }
    
    /**
     * Set product category
     * 
     * @param category the category to set
     */
    public void setCategory(Category category) {
        this.category = category;
    }
    
    /**
     * Get product brand name
     * 
     * @return the brand name
     */
    public String getBrand() {
        return brand;
    }
    
    /**
     * Get the product price
     * 
     * @return the product price
     */
    public BigDecimal getPrice() {
        // In a real implementation, this would likely query the Price entity
        // For now, we'll return a placeholder price
        return new BigDecimal("9.99");
    }
    
    /**
     * Set product brand name
     * 
     * @param brand the brand name to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    /**
     * Get product weight in kilograms
     * 
     * @return the weight
     */
    public Double getWeight() {
        return weight;
    }
    
    /**
     * Set product weight in kilograms
     * 
     * @param weight the weight to set
     */
    public void setWeight(Double weight) {
        this.weight = weight;
    }
    
    /**
     * Get product dimensions
     * 
     * @return the dimensions
     */
    public String getDimensions() {
        return dimensions;
    }
    
    /**
     * Set product dimensions
     * 
     * @param dimensions the dimensions to set
     */
    public void setDimensions(String dimensions) {
        this.dimensions = dimensions;
    }
    
    /**
     * Get product status
     * 
     * @return the status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Set product status
     * 
     * @param status the status to set (ACTIVE, INACTIVE, DISCONTINUED)
     */
    public void setStatus(String status) {
        // TODO: Consider implementing validation to ensure only valid status values are set
        this.status = status;
    }
    
    /**
     * Check if product is active
     * 
     * @return true if product status is "ACTIVE", false otherwise
     */
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
    
    /**
     * Get product tags
     * 
     * @return the set of tags
     */
    public Set<String> getTags() {
        return tags;
    }
    
    /**
     * Set product tags
     * 
     * @param tags the set of tags to set
     */
    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
    
    /**
     * Add a tag to product tags
     * 
     * @param tag the tag to add
     * @return true if tag was added, false if tag already existed
     */
    public boolean addTag(String tag) {
        return this.tags.add(tag);
    }
    
    /**
     * Remove a tag from product tags
     * 
     * @param tag the tag to remove
     * @return true if tag was removed, false if tag didn't exist
     */
    public boolean removeTag(String tag) {
        return this.tags.remove(tag);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Product product = (Product) o;
        return Objects.equals(sku, product.sku);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), sku);
    }
    
    @Override
    public String toString() {
        return "Product{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", brand='" + brand + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}