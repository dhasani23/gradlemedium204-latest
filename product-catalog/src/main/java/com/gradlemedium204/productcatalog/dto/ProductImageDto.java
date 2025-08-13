package com.gradlemedium204.productcatalog.dto;

import com.gradlemedium204.common.dto.BaseDto;

/**
 * Data transfer object for product image information.
 * This DTO provides a data container for transferring product image data between layers
 * and across system boundaries.
 */
public class ProductImageDto extends BaseDto {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Product identifier that this image is associated with
     */
    private Long productId;
    
    /**
     * URL or path to the image
     */
    private String url;
    
    /**
     * URL or path to the image (alias for url)
     */
    private String imageUrl;
    
    /**
     * Flag indicating if this is the primary image for the product
     */
    private Boolean isPrimary;
    
    /**
     * Image type (e.g., "main", "thumbnail", "gallery")
     */
    private String imageType;
    
    /**
     * Sort order for display purposes
     */
    private Integer sortOrder;
    
    /**
     * Alternative text for the image
     */
    private String altText;
    
    /**
     * Default constructor
     */
    public ProductImageDto() {
        // Default constructor
    }
    
    /**
     * Constructor with ID
     * 
     * @param id Image identifier
     */
    public ProductImageDto(Long id) {
        super(id);
    }
    
    /**
     * Get product ID
     * 
     * @return The product identifier
     */
    public Long getProductId() {
        return productId;
    }
    
    /**
     * Set product ID
     * 
     * @param productId The product identifier
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    /**
     * Get image URL
     * 
     * @return The image URL
     */
    public String getUrl() {
        return url;
    }
    
    /**
     * Set image URL
     * 
     * @param url The image URL
     */
    public void setUrl(String url) {
        this.url = url;
    }
    
    /**
     * Get image URL (alias for getUrl)
     * 
     * @return The image URL
     */
    public String getImageUrl() {
        return imageUrl != null ? imageUrl : url;
    }
    
    /**
     * Set image URL (alias for setUrl)
     * 
     * @param imageUrl The image URL
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        // Also set url for backwards compatibility
        this.url = imageUrl;
    }
    
    /**
     * Get primary image flag
     * 
     * @return True if this is the primary image, false otherwise
     */
    public Boolean getIsPrimary() {
        return isPrimary;
    }
    
    /**
     * Set primary image flag
     * 
     * @param isPrimary True if this is the primary image, false otherwise
     */
    public void setIsPrimary(Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }
    
    /**
     * Get image type
     * 
     * @return The image type
     */
    public String getImageType() {
        return imageType;
    }
    
    /**
     * Set image type
     * 
     * @param imageType The image type
     */
    public void setImageType(String imageType) {
        this.imageType = imageType;
    }
    
    /**
     * Get sort order
     * 
     * @return The sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }
    
    /**
     * Set sort order
     * 
     * @param sortOrder The sort order
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }
    
    /**
     * Get alt text
     * 
     * @return The alternative text
     */
    public String getAltText() {
        return altText;
    }
    
    /**
     * Set alt text
     * 
     * @param altText The alternative text
     */
    public void setAltText(String altText) {
        this.altText = altText;
    }
    
    @Override
    public String toString() {
        return "ProductImageDto{" +
               "id=" + getId() +
               ", productId=" + productId +
               ", url='" + url + '\'' +
               ", imageType='" + imageType + '\'' +
               ", sortOrder=" + sortOrder +
               ", altText='" + altText + '\'' +
               ", isPrimary=" + isPrimary +
               '}';
    }
}