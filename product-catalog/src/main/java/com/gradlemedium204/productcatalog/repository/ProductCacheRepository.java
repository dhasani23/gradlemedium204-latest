package com.gradlemedium204.productcatalog.repository;

import com.gradlemedium204.awsintegration.service.DynamoDbService;
import com.gradlemedium204.awsintegration.model.DynamoDbItem;
import com.gradlemedium204.productcatalog.dto.ProductCacheDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * DynamoDB repository for caching frequently accessed product data
 * Implements caching mechanism for product data using AWS DynamoDB
 */
@Repository
public class ProductCacheRepository {

    /**
     * DynamoDB service for performing database operations
     */
    private final DynamoDbService dynamoDbService;

    /**
     * DynamoDB table name for product cache
     */
    private final String tableName;

    /**
     * Constant for product ID attribute in DynamoDB
     */
    private static final String PRODUCT_ID_ATTR = "productId";
    
    /**
     * Constant for popularity score attribute in DynamoDB
     */
    private static final String POPULARITY_SCORE_ATTR = "popularityScore";

    /**
     * Constructor for ProductCacheRepository
     *
     * @param dynamoDbService DynamoDbService for database operations
     * @param tableName DynamoDB table name for product cache
     */
    @Autowired
    public ProductCacheRepository(DynamoDbService dynamoDbService, 
                                 @Value("${aws.dynamodb.product-cache.table-name}") String tableName) {
        this.dynamoDbService = dynamoDbService;
        this.tableName = tableName;
    }

    /**
     * Saves a product to the cache
     *
     * @param productCache The product cache data to save
     */
    public void save(ProductCacheDto productCache) {
        if (productCache == null || productCache.getProductId() == null) {
            throw new IllegalArgumentException("Product cache or product ID cannot be null");
        }

        try {
            // Create DynamoDbItem with the appropriate attributes
            DynamoDbItem item = new DynamoDbItem();
            item.setTableName(tableName);
            item.setPartitionKey(productCache.getProductId().toString());
            
            Map<String, Object> attributes = new HashMap<>();
            
            if (productCache.getName() != null) {
                attributes.put("name", productCache.getName());
            }
            
            if (productCache.getDescription() != null) {
                attributes.put("description", productCache.getDescription());
            }
            
            if (productCache.getPrice() != null) {
                attributes.put("price", productCache.getPrice());
            }
            
            if (productCache.getCategoryId() != null) {
                attributes.put("categoryId", productCache.getCategoryId());
            }
            
            if (productCache.getPopularityScore() != null) {
                attributes.put(POPULARITY_SCORE_ATTR, productCache.getPopularityScore());
            }
            
            if (productCache.getLastAccessedTime() != null) {
                attributes.put("lastAccessedTime", productCache.getLastAccessedTime().getTime());
            }
            
            item.setAttributes(attributes);
            dynamoDbService.putItem(item);
        } catch (Exception e) {
            // Log error but don't fail the application as cache is non-critical
            // TODO: Add proper logging
            System.err.println("Failed to save product to cache: " + e.getMessage());
        }
    }

    /**
     * Finds a cached product by ID
     *
     * @param productId The product ID to search for
     * @return Optional containing the product if found
     */
    public Optional<ProductCacheDto> findById(Long productId) {
        if (productId == null) {
            return Optional.empty();
        }

        try {
            DynamoDbItem item = dynamoDbService.getItem(tableName, productId.toString(), null);
            
            if (item == null || item.getAttributes() == null || item.getAttributes().isEmpty()) {
                return Optional.empty();
            }
            
            // Convert DynamoDbItem to ProductCacheDto
            ProductCacheDto dto = new ProductCacheDto();
            dto.setProductId(productId);
            
            Map<String, Object> attributes = item.getAttributes();
            
            if (attributes.containsKey("name")) {
                dto.setName(attributes.get("name").toString());
            }
            
            if (attributes.containsKey("description")) {
                dto.setDescription(attributes.get("description").toString());
            }
            
            if (attributes.containsKey("price")) {
                dto.setPrice(Double.valueOf(attributes.get("price").toString()));
            }
            
            if (attributes.containsKey("categoryId")) {
                dto.setCategoryId(Long.valueOf(attributes.get("categoryId").toString()));
            }
            
            if (attributes.containsKey(POPULARITY_SCORE_ATTR)) {
                dto.setPopularityScore(Integer.valueOf(attributes.get(POPULARITY_SCORE_ATTR).toString()));
            }
            
            if (attributes.containsKey("lastAccessedTime")) {
                dto.setLastAccessedTime(new java.util.Date(Long.valueOf(attributes.get("lastAccessedTime").toString())));
            }
            
            return Optional.of(dto);
        } catch (Exception e) {
            // Log error but return empty as cache is non-critical
            // TODO: Add proper logging
            System.err.println("Failed to find product in cache: " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Deletes a product from cache by ID
     *
     * @param productId The product ID to delete
     */
    public void deleteById(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }

        try {
            dynamoDbService.deleteItem(tableName, productId.toString(), null);
        } catch (Exception e) {
            // Log error but don't fail the application as cache is non-critical
            // TODO: Add proper logging
            System.err.println("Failed to delete product from cache: " + e.getMessage());
        }
    }

    /**
     * Finds popular products from cache
     * 
     * @param limit Maximum number of products to return
     * @return List of popular products sorted by popularity score
     */
    public List<ProductCacheDto> findPopularProducts(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10; // Default limit if not specified or invalid
        }

        try {
            // Get all items for the table (limited approach for now)
            List<DynamoDbItem> items = dynamoDbService.query(tableName, "");
            
            if (items == null || items.isEmpty()) {
                return new ArrayList<>();
            }
            
            // Convert items to DTOs and sort by popularity score in descending order
            return items.stream()
                .map(item -> {
                    ProductCacheDto dto = new ProductCacheDto();
                    
                    try {
                        dto.setProductId(Long.valueOf(item.getPartitionKey()));
                        
                        Map<String, Object> attributes = item.getAttributes();
                        
                        if (attributes.containsKey("name")) {
                            dto.setName(attributes.get("name").toString());
                        }
                        
                        if (attributes.containsKey("description")) {
                            dto.setDescription(attributes.get("description").toString());
                        }
                        
                        if (attributes.containsKey("price")) {
                            dto.setPrice(Double.valueOf(attributes.get("price").toString()));
                        }
                        
                        if (attributes.containsKey("categoryId")) {
                            dto.setCategoryId(Long.valueOf(attributes.get("categoryId").toString()));
                        }
                        
                        if (attributes.containsKey(POPULARITY_SCORE_ATTR)) {
                            dto.setPopularityScore(Integer.valueOf(attributes.get(POPULARITY_SCORE_ATTR).toString()));
                        }
                        
                        if (attributes.containsKey("lastAccessedTime")) {
                            dto.setLastAccessedTime(new java.util.Date(Long.valueOf(attributes.get("lastAccessedTime").toString())));
                        }
                    } catch (Exception e) {
                        // Skip this item if there's an error
                        System.err.println("Error converting DynamoDB item to DTO: " + e.getMessage());
                    }
                    
                    return dto;
                })
                .filter(dto -> dto.getProductId() != null && dto.getPopularityScore() != null)
                .sorted((p1, p2) -> p2.getPopularityScore().compareTo(p1.getPopularityScore()))
                .limit(limit)
                .collect(Collectors.toList());
        } catch (Exception e) {
            // Log error but return empty list as cache is non-critical
            // TODO: Add proper logging
            System.err.println("Failed to find popular products in cache: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}