package com.gradlemedium204.common.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Standard pagination request object for handling paginated data requests.
 * This class encapsulates common pagination parameters such as page number,
 * page size, and sorting information used across the application.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaginationRequest {
    
    /**
     * Zero-based page number
     */
    private int page;
    
    /**
     * Number of items per page
     */
    private int size;
    
    /**
     * Field name to sort by
     */
    private String sortBy;
    
    /**
     * Sort direction (ASC or DESC)
     */
    private String sortDirection;
    
    /**
     * Default maximum page size to prevent excessive data loading
     */
    private static final int MAX_PAGE_SIZE = 100;
    
    /**
     * Default page size when none is specified
     */
    private static final int DEFAULT_PAGE_SIZE = 20;
    
    /**
     * Default page number when none is specified
     */
    private static final int DEFAULT_PAGE_NUMBER = 0;
    
    /**
     * Default sort direction
     */
    private static final String DEFAULT_SORT_DIRECTION = "ASC";
    
    /**
     * Calculates the offset for database queries based on page number and size.
     * 
     * @return The offset value for pagination queries
     */
    public int getOffset() {
        return page * size;
    }
    
    /**
     * Validates if the requested page size is within acceptable limits.
     * 
     * @return true if the page size is valid, false otherwise
     */
    public boolean isValidPageSize() {
        // Page size should be positive and not exceed maximum allowed size
        return size > 0 && size <= MAX_PAGE_SIZE;
    }
    
    /**
     * Creates a default pagination request with standard values.
     * 
     * @return A new PaginationRequest with default settings
     */
    public static PaginationRequest getDefaultRequest() {
        return PaginationRequest.builder()
                .page(DEFAULT_PAGE_NUMBER)
                .size(DEFAULT_PAGE_SIZE)
                .sortDirection(DEFAULT_SORT_DIRECTION)
                .build();
    }
    
    /**
     * Normalizes the pagination request by applying constraints and defaults.
     * 
     * @return A normalized PaginationRequest
     */
    public PaginationRequest normalize() {
        // Apply default page number if negative
        if (page < 0) {
            page = DEFAULT_PAGE_NUMBER;
        }
        
        // Apply size constraints
        if (size <= 0) {
            size = DEFAULT_PAGE_SIZE;
        } else if (size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }
        
        // Normalize sort direction
        if (sortDirection == null || 
            (!sortDirection.equalsIgnoreCase("ASC") && !sortDirection.equalsIgnoreCase("DESC"))) {
            sortDirection = DEFAULT_SORT_DIRECTION;
        } else {
            sortDirection = sortDirection.toUpperCase();
        }
        
        return this;
    }
    
    /**
     * Validates if this pagination request has sorting information.
     * 
     * @return true if sorting information is present, false otherwise
     */
    public boolean hasSorting() {
        return sortBy != null && !sortBy.trim().isEmpty();
    }
    
    /**
     * FIXME: Consider adding support for multiple sort fields and directions
     * This would allow more complex sorting scenarios but requires changes to the data model
     */
    
    /**
     * TODO: Add validation for sort field names against a whitelist of allowed fields
     * to prevent potential SQL injection or errors with invalid field names
     */
}