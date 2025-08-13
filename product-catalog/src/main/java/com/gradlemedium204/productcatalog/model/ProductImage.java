package com.gradlemedium204.productcatalog.model;

import com.gradlemedium204.common.entity.BaseEntity;

import javax.persistence.*;
import java.util.Objects;

/**
 * Entity representing product images with metadata.
 * This class extends BaseEntity to inherit common fields like id, createdAt, and updatedAt.
 * It stores information about product images including URLs, alternative text,
 * whether it's a primary image, display order, and image type.
 */
@Entity
@Table(name = "product_images")
public class ProductImage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(name = "image_url", nullable = false, length = 500)
    private String imageUrl;
    
    @Column(name = "alt_text", length = 255)
    private String altText;
    
    @Column(name = "is_primary")
    private Boolean isPrimary;
    
    @Column(name = "sort_order")
    private Integer sortOrder;
    
    @Column(name = "image_type", length = 20)
    private String imageType;
    
    /**
     * Default constructor required by JPA
     */
    public ProductImage() {
    }
    
    /**
     * Constructor with required fields
     * 
     * @param product Associated product
     * @param imageUrl Image URL
     */
    public ProductImage(Product product, String imageUrl) {
        this.product = product;
        this.imageUrl = imageUrl;
        this.isPrimary = false; // Default to non-primary
        this.sortOrder = 999; // Default to low priority
    }
    
    /**
     * Constructor with all fields
     * 
     * @param product Associated product
     * @param imageUrl Image URL
     * @param altText Alternative text
     * @param isPrimary Primary image flag
     * @param sortOrder Display order
     * @param imageType Image type
     */
    public ProductImage(Product product, String imageUrl, String altText, 
                       Boolean isPrimary, Integer sortOrder, String imageType) {
        this.product = product;
        this.imageUrl = imageUrl;
        this.altText = altText;
        this.isPrimary = isPrimary;
        this.sortOrder = sortOrder;
        this.imageType = imageType;
    }
    
    /**
     * Get image ID
     * 
     * @return the image ID
     */
    public Long getId() {
        return super.getId();
    }
    
    /**
     * Get associated product
     * 
     * @return the associated product
     */
    public Product getProduct() {
        return product;
    }
    
    /**
     * Set associated product
     * 
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }
    
    /**
     * Get image URL
     * 
     * @return the image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }
    
    /**
     * Set image URL
     * 
     * @param imageUrl the image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    /**
     * Get alternative text
     * 
     * @return the alternative text
     */
    public String getAltText() {
        return altText;
    }
    
    /**
     * Set alternative text
     * 
     * @param altText the alternative text to set
     */
    public void setAltText(String altText) {
        this.altText = altText;
    }
    
    /**
     * Check if this is the primary image
     * 
     * @return true if this is the primary image, false otherwise
     */
    public Boolean isPrimary() {
        return isPrimary != null && isPrimary;
    }
    
    /**
     * Set primary image flag
     * 
     * @param isPrimary the primary image flag to set
     */
    public void setPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
    
    /**
     * Get sort order
     * 
     * @return the sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    /**
     * Set sort order
     * 
     * @param sortOrder the sort order to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    /**
     * Get image type
     * 
     * @return the image type
     */
    public String getImageType() {
        return imageType;
    }
    
    /**
     * Set image type
     * 
     * @param imageType the image type to set (THUMBNAIL, MEDIUM, LARGE)
     */
    public void setImageType(String imageType) {
        // TODO: Consider implementing validation to ensure only valid image types are set
        this.imageType = imageType;
    }
    
    /**
     * Checks if image is of thumbnail type
     * 
     * @return true if image type is THUMBNAIL
     */
    public boolean isThumbnail() {
        return "THUMBNAIL".equals(imageType);
    }
    
    /**
     * Checks if image is of medium type
     * 
     * @return true if image type is MEDIUM
     */
    public boolean isMedium() {
        return "MEDIUM".equals(imageType);
    }
    
    /**
     * Checks if image is of large type
     * 
     * @return true if image type is LARGE
     */
    public boolean isLarge() {
        return "LARGE".equals(imageType);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ProductImage that = (ProductImage) o;
        return Objects.equals(getId(), that.getId()) &&
               Objects.equals(imageUrl, that.imageUrl) &&
               Objects.equals(product, that.product);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), imageUrl, product);
    }
    
    @Override
    public String toString() {
        return "ProductImage{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getId() : null) +
                ", imageUrl='" + imageUrl + '\'' +
                ", isPrimary=" + isPrimary +
                ", imageType='" + imageType + '\'' +
                '}';
    }
    
    /**
     * Get URL (alias for getImageUrl)
     * 
     * @return the image URL
     */
    public String getUrl() {
        return imageUrl;
    }
    
    /**
     * Set URL (alias for setImageUrl)
     * 
     * @param url the URL to set
     */
    public void setUrl(String url) {
        this.imageUrl = url;
    }
    
    /**
     * Get image type (alias for getImageType)
     * 
     * @return the image type
     */
    public String getType() {
        return imageType;
    }
    
    /**
     * Set image type (alias for setImageType)
     * 
     * @param type the type to set
     */
    public void setType(String type) {
        this.imageType = type;
    }
    
    /**
     * Get primary image flag
     * 
     * @return true if this is the primary image, false otherwise
     */
    public Boolean getIsPrimary() {
        return isPrimary;
    }
    
    /**
     * Set primary image flag
     * 
     * @param isPrimary the primary image flag to set
     */
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
}