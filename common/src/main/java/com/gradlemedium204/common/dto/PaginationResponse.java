package com.gradlemedium204.common.dto;

import lombok.Data;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Collections;

/**
 * Pagination response wrapper containing paginated data and metadata.
 * This class provides a standardized structure for returning paginated data
 * from service methods and REST endpoints, including metadata about pagination state.
 *
 * @param <T> The type of elements in the content list
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaginationResponse<T> {

    /**
     * The actual content items for the current page
     */
    private List<T> content;

    /**
     * Total number of elements across all pages
     */
    private long totalElements;

    /**
     * Total number of pages
     */
    private int totalPages;

    /**
     * Current page number (0-based)
     */
    private int currentPage;

    /**
     * Number of items per page
     */
    private int size;

    /**
     * Indicates if there's a next page available
     */
    private boolean hasNext;

    /**
     * Indicates if there's a previous page available
     */
    private boolean hasPrevious;

    /**
     * Creates a pagination response from content, total elements, and pagination request.
     * This method calculates pagination metadata automatically.
     *
     * @param content The list of items for the current page
     * @param totalElements Total count of items across all pages
     * @param request The pagination request that generated this response
     * @param <T> The type of elements in the content list
     * @return A fully populated PaginationResponse
     */
    public static <T> PaginationResponse<T> of(List<T> content, long totalElements, PaginationRequest request) {
        // Normalize the request to ensure valid parameters
        request = request.normalize();
        
        int size = request.getSize();
        int currentPage = request.getPage();
        
        // Calculate total pages, handling the case of zero elements
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        
        // Calculate pagination state
        boolean hasNext = currentPage < totalPages - 1;
        boolean hasPrevious = currentPage > 0;
        
        return PaginationResponse.<T>builder()
                .content(content != null ? content : Collections.emptyList())
                .totalElements(totalElements)
                .totalPages(totalPages)
                .currentPage(currentPage)
                .size(size)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
    }

    /**
     * Creates an empty pagination response with no content and zero counts.
     *
     * @param <T> The type of elements in the content list
     * @return An empty PaginationResponse
     */
    public static <T> PaginationResponse<T> empty() {
        return PaginationResponse.<T>builder()
                .content(Collections.emptyList())
                .totalElements(0)
                .totalPages(0)
                .currentPage(0)
                .size(0)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }
    
    /**
     * Convenience method to check if the response has any content.
     * 
     * @return true if the content list is not empty, false otherwise
     */
    public boolean hasContent() {
        return content != null && !content.isEmpty();
    }
    
    /**
     * Returns the number of elements in the current page.
     *
     * @return The size of the content list
     */
    public int getNumberOfElements() {
        return content != null ? content.size() : 0;
    }
    
    /**
     * TODO: Add method to convert to a Page object for Spring Data compatibility
     */
    
    /**
     * FIXME: Edge case handling when total elements is zero but content is provided
     * Currently this might lead to inconsistent pagination metadata
     */
}