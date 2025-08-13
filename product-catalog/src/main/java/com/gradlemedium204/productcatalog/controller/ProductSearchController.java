package com.gradlemedium204.productcatalog.controller;

import com.gradlemedium204.common.dto.ResponseDto;
import com.gradlemedium204.productcatalog.dto.ProductDto;
import com.gradlemedium204.productcatalog.dto.ProductSearchDto;
import com.gradlemedium204.productcatalog.service.ProductSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST controller for product search and filtering endpoints.
 * Provides various search methods to find products based on different criteria.
 * 
 * @author gradlemedium204
 */
@RestController
@RequestMapping("/api/products/search")
@Validated
public class ProductSearchController {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductSearchController.class);
    
    private final ProductSearchService productSearchService;
    
    /**
     * Constructor for ProductSearchController with required dependencies.
     * 
     * @param productSearchService Service for product search operations
     */
    @Autowired
    public ProductSearchController(ProductSearchService productSearchService) {
        this.productSearchService = productSearchService;
    }
    
    /**
     * Search products endpoint with multiple filtering options.
     * This is the main search endpoint that supports complex search criteria.
     * 
     * @param searchDto DTO containing search parameters and filters
     * @return Response with list of matching products
     */
    @PostMapping
    public ResponseEntity<ResponseDto<List<ProductDto>>> searchProducts(
            @RequestBody ProductSearchDto searchDto) {
        logger.info("Received request to search products with criteria: {}", searchDto);
        
        try {
            List<ProductDto> products = productSearchService.searchProducts(searchDto);
            
            logger.debug("Found {} products matching search criteria", products.size());
            return ResponseEntity.ok(ResponseDto.success(products, 
                    String.format("Found %d products matching search criteria", products.size()), 
                    HttpStatus.OK.value()));
        } catch (Exception e) {
            logger.error("Error searching products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDto.error("Error searching products: " + e.getMessage(), 
                            "SEARCH_ERROR", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
    
    /**
     * Search products by keyword endpoint.
     * Searches product names, descriptions, and SKUs for the given keyword.
     * 
     * @param keyword Search keyword
     * @return Response with list of matching products
     */
    @GetMapping("/keyword/{keyword}")
    public ResponseEntity<ResponseDto<List<ProductDto>>> searchByKeyword(
            @PathVariable String keyword) {
        logger.info("Received request to search products by keyword: {}", keyword);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ResponseDto.error("Search keyword cannot be empty", 
                            "INVALID_PARAMETER", HttpStatus.BAD_REQUEST.value()));
        }
        
        try {
            List<ProductDto> products = productSearchService.searchByKeyword(keyword);
            
            logger.debug("Found {} products matching keyword: {}", products.size(), keyword);
            return ResponseEntity.ok(ResponseDto.success(products, 
                    String.format("Found %d products matching '%s'", products.size(), keyword), 
                    HttpStatus.OK.value()));
        } catch (Exception e) {
            logger.error("Error searching products by keyword: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDto.error("Error searching by keyword: " + e.getMessage(), 
                            "SEARCH_ERROR", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
    
    /**
     * Search products by category endpoint.
     * Returns all products belonging to a specific category.
     * 
     * @param categoryId Category ID
     * @return Response with list of products in the category
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ResponseDto<List<ProductDto>>> searchByCategory(
            @PathVariable Long categoryId) {
        logger.info("Received request to search products by category ID: {}", categoryId);
        
        try {
            List<ProductDto> products = productSearchService.searchByCategory(categoryId);
            
            logger.debug("Found {} products in category ID: {}", products.size(), categoryId);
            return ResponseEntity.ok(ResponseDto.success(products, 
                    String.format("Found %d products in category", products.size()), 
                    HttpStatus.OK.value()));
        } catch (Exception e) {
            logger.error("Error searching products by category: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDto.error("Error searching by category: " + e.getMessage(), 
                            "SEARCH_ERROR", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
    
    /**
     * Search products by price range endpoint.
     * Returns products with prices within the specified range.
     * 
     * @param minPrice Minimum price (optional)
     * @param maxPrice Maximum price (optional)
     * @return Response with list of products in price range
     */
    @GetMapping("/price")
    public ResponseEntity<ResponseDto<List<ProductDto>>> searchByPriceRange(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        logger.info("Received request to search products by price range: min={}, max={}", 
                minPrice, maxPrice);
        
        // Validate at least one parameter is provided
        if (minPrice == null && maxPrice == null) {
            return ResponseEntity.badRequest()
                    .body(ResponseDto.error("At least one price parameter (minPrice or maxPrice) must be provided", 
                            "INVALID_PARAMETER", HttpStatus.BAD_REQUEST.value()));
        }
        
        // Validate price values
        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            return ResponseEntity.badRequest()
                    .body(ResponseDto.error("Minimum price cannot be negative", 
                            "INVALID_PARAMETER", HttpStatus.BAD_REQUEST.value()));
        }
        
        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest()
                    .body(ResponseDto.error("Maximum price must be greater than zero", 
                            "INVALID_PARAMETER", HttpStatus.BAD_REQUEST.value()));
        }
        
        // Validate min price is less than max price if both are provided
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            return ResponseEntity.badRequest()
                    .body(ResponseDto.error("Minimum price cannot be greater than maximum price", 
                            "INVALID_PARAMETER", HttpStatus.BAD_REQUEST.value()));
        }
        
        try {
            List<ProductDto> products = productSearchService.searchByPriceRange(minPrice, maxPrice);
            
            String message;
            if (minPrice != null && maxPrice != null) {
                message = String.format("Found %d products with price between %s and %s", 
                        products.size(), minPrice, maxPrice);
            } else if (minPrice != null) {
                message = String.format("Found %d products with price greater than or equal to %s", 
                        products.size(), minPrice);
            } else {
                message = String.format("Found %d products with price less than or equal to %s", 
                        products.size(), maxPrice);
            }
            
            logger.debug(message);
            return ResponseEntity.ok(ResponseDto.success(products, message, HttpStatus.OK.value()));
        } catch (IllegalArgumentException e) {
            logger.error("Invalid price range parameters: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ResponseDto.error("Invalid price range: " + e.getMessage(), 
                            "INVALID_PARAMETER", HttpStatus.BAD_REQUEST.value()));
        } catch (Exception e) {
            logger.error("Error searching products by price range: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDto.error("Error searching by price range: " + e.getMessage(), 
                            "SEARCH_ERROR", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
    
    /**
     * Get popular products endpoint.
     * Returns products based on popularity metrics.
     * 
     * @param limit Maximum number of products to return (optional, default is 10)
     * @return Response with list of popular products
     */
    @GetMapping("/popular")
    public ResponseEntity<ResponseDto<List<ProductDto>>> getPopularProducts(
            @RequestParam(required = false) Integer limit) {
        logger.info("Received request to get popular products with limit: {}", limit);
        
        // Apply default limit if not provided or negative
        if (limit == null || limit <= 0) {
            limit = 10;
            logger.debug("Using default limit: {}", limit);
        }
        
        // Apply maximum limit to prevent performance issues
        final int MAX_LIMIT = 100;
        if (limit > MAX_LIMIT) {
            limit = MAX_LIMIT;
            logger.debug("Limiting results to maximum allowed: {}", MAX_LIMIT);
        }
        
        try {
            List<ProductDto> products = productSearchService.getPopularProducts(limit);
            
            logger.debug("Retrieved {} popular products", products.size());
            return ResponseEntity.ok(ResponseDto.success(products, 
                    String.format("Retrieved %d popular products", products.size()), 
                    HttpStatus.OK.value()));
        } catch (Exception e) {
            logger.error("Error retrieving popular products: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResponseDto.error("Error retrieving popular products: " + e.getMessage(), 
                            "SEARCH_ERROR", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
    
    // TODO: Add endpoint for searching products by tags
    
    // TODO: Add endpoint for searching products with specific attributes
    
    // TODO: Add support for pagination in search results
    
    // FIXME: Improve error handling for search operations with invalid parameters
}