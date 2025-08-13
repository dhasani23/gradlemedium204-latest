package com.gradlemedium204.productcatalog.dto;

import com.gradlemedium204.common.dto.BaseDto;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Data transfer object for product search requests and responses.
 * This class contains various filter parameters that can be used to narrow down product searches.
 */
public class ProductSearchDto extends BaseDto {

    private static final long serialVersionUID = 1L;
    
    /**
     * Search keyword for text-based searches
     */
    private String keyword;
    
    /**
     * Category identifier to filter products by category
     */
    private Long categoryId;
    
    /**
     * Minimum price threshold for price range filtering
     */
    private BigDecimal minPrice;
    
    /**
     * Maximum price threshold for price range filtering
     */
    private BigDecimal maxPrice;
    
    /**
     * Brand name to filter products by specific brand
     */
    private String brand;
    
    /**
     * Collection of tags to filter products with matching tags
     */
    private Set<String> tags;
    
    /**
     * Field name to sort results by (e.g., "price", "name", "createdAt")
     */
    private String sortBy;
    
    /**
     * Sort direction ("ASC" for ascending, "DESC" for descending)
     */
    private String sortOrder;
    
    /**
     * Page number for pagination (0-based)
     */
    private Integer page;
    
    /**
     * Number of items per page for pagination
     */
    private Integer size;
    
    /**
     * Status to filter by (e.g., "ACTIVE", "DISCONTINUED")
     */
    private String status;
    
    /**
     * Sorting direction (alias for sortOrder)
     */
    private String sortDirection;
    
    /**
     * Result limit (alias for size)
     */
    private Integer limit;
    
    /**
     * Result offset
     */
    private Integer offset;
    
    /**
     * Default constructor
     */
    public ProductSearchDto() {
        // Initialize empty collection to avoid null pointer exceptions
        this.tags = new HashSet<>();
    }
    
    /**
     * Get status
     * 
     * @return the status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Set status
     * 
     * @param status the status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Get sort direction (alias for getSortOrder)
     * 
     * @return the sort direction
     */
    public String getSortDirection() {
        return sortDirection != null ? sortDirection : sortOrder;
    }
    
    /**
     * Set sort direction (alias for setSortOrder)
     * 
     * @param sortDirection the sort direction to set
     */
    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection;
        // Also set sortOrder for backwards compatibility
        this.sortOrder = sortDirection;
    }
    
    /**
     * Get limit (alias for getSize)
     * 
     * @return the limit
     */
    public Integer getLimit() {
        return limit != null ? limit : size;
    }
    
    /**
     * Set limit (alias for setSize)
     * 
     * @param limit the limit to set
     */
    public void setLimit(Integer limit) {
        this.limit = limit;
        // Also set size for backwards compatibility
        this.size = limit;
    }
    
    /**
     * Get offset (calculated from page and size if not set directly)
     * 
     * @return the offset
     */
    public Integer getOffset() {
        if (offset != null) {
            return offset;
        }
        
        // Calculate from page and size if available
        if (page != null && size != null) {
            return page * size;
        }
        
        return 0;
    }
    
    /**
     * Set offset
     * 
     * @param offset the offset to set
     */
    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    /**
     * Returns the search keyword
     * 
     * @return the search keyword
     */
    public String getKeyword() {
        return keyword;
    }

    /**
     * Sets the search keyword
     * 
     * @param keyword the search keyword to set
     */
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    /**
     * Returns the category ID filter
     * 
     * @return the category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the category ID filter
     * 
     * @param categoryId the category ID to set
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Returns the minimum price filter
     * 
     * @return the minimum price
     */
    public BigDecimal getMinPrice() {
        return minPrice;
    }

    /**
     * Sets the minimum price filter
     * 
     * @param minPrice the minimum price to set
     */
    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    /**
     * Returns the maximum price filter
     * 
     * @return the maximum price
     */
    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    /**
     * Sets the maximum price filter
     * 
     * @param maxPrice the maximum price to set
     */
    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    /**
     * Returns the brand name filter
     * 
     * @return the brand name
     */
    public String getBrand() {
        return brand;
    }

    /**
     * Sets the brand name filter
     * 
     * @param brand the brand name to set
     */
    public void setBrand(String brand) {
        this.brand = brand;
    }

    /**
     * Returns the set of tag filters
     * 
     * @return the set of tags
     */
    public Set<String> getTags() {
        return tags;
    }

    /**
     * Sets the tag filters
     * 
     * @param tags the set of tags to set
     */
    public void setTags(Set<String> tags) {
        this.tags = tags != null ? tags : new HashSet<>();
    }

    /**
     * Returns the sort field name
     * 
     * @return the sort field
     */
    public String getSortBy() {
        return sortBy;
    }

    /**
     * Sets the sort field name
     * 
     * @param sortBy the sort field to set
     */
    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    /**
     * Returns the sort order direction
     * 
     * @return the sort order
     */
    public String getSortOrder() {
        return sortOrder;
    }

    /**
     * Sets the sort order direction
     * 
     * @param sortOrder the sort order to set (ASC or DESC)
     */
    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * Returns the page number
     * 
     * @return the page number
     */
    public Integer getPage() {
        return page;
    }

    /**
     * Sets the page number
     * 
     * @param page the page number to set
     */
    public void setPage(Integer page) {
        this.page = page;
    }

    /**
     * Returns the page size
     * 
     * @return the page size
     */
    public Integer getSize() {
        return size;
    }

    /**
     * Sets the page size
     * 
     * @param size the page size to set
     */
    public void setSize(Integer size) {
        this.size = size;
    }
    
    /**
     * Checks if any search filters are applied
     * 
     * @return true if any filter is set, false otherwise
     */
    public boolean hasFilters() {
        return keyword != null || 
               categoryId != null || 
               minPrice != null || 
               maxPrice != null || 
               brand != null || 
               (tags != null && !tags.isEmpty());
    }
    
    /**
     * Validates that the price range is logical (min <= max)
     * 
     * @return true if price range is valid or not set, false otherwise
     */
    public boolean isValidPriceRange() {
        // If both price limits are null, there's no range to validate
        if (minPrice == null || maxPrice == null) {
            return true;
        }
        
        // Check if minimum price is less than or equal to maximum price
        return minPrice.compareTo(maxPrice) <= 0;
    }
    
    @Override
    public String toString() {
        return "ProductSearchDto{" +
                "keyword='" + keyword + '\'' +
                ", categoryId=" + categoryId +
                ", minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", brand='" + brand + '\'' +
                ", tags=" + tags +
                ", sortBy='" + sortBy + '\'' +
                ", sortOrder='" + sortOrder + '\'' +
                ", page=" + page +
                ", size=" + size +
                ", status='" + status + '\'' +
                ", limit=" + limit +
                ", offset=" + offset +
                ", id=" + getId() +
                '}';
    }
}