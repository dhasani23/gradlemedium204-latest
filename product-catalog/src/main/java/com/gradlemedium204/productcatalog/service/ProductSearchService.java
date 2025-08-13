package com.gradlemedium204.productcatalog.service;

import com.gradlemedium204.productcatalog.dto.ProductDto;
import com.gradlemedium204.productcatalog.dto.ProductSearchDto;
import com.gradlemedium204.productcatalog.mapper.ProductMapper;
import com.gradlemedium204.productcatalog.model.Category;
import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.repository.CategoryRepository;
import com.gradlemedium204.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for product search and filtering operations.
 * Provides methods to search products based on various criteria like keywords,
 * categories, price ranges, and popularity.
 *
 * @author gradlemedium204
 */
@Service
public class ProductSearchService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductSearchService.class);
    
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Constructor for ProductSearchService with required dependencies.
     *
     * @param productRepository Repository for product database operations
     * @param productMapper Mapper for product entity to DTO conversion
     */
    @Autowired
    public ProductSearchService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    /**
     * Search products with various filters provided in the search DTO.
     * Supports filtering by name, category, brand, price range, and tags.
     * 
     * @param searchDto The search criteria DTO
     * @return List of matching product DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductDto> searchProducts(ProductSearchDto searchDto) {
        if (searchDto == null) {
            return Collections.emptyList();
        }

        logger.debug("Searching products with criteria: {}", searchDto);

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> query = cb.createQuery(Product.class);
        Root<Product> root = query.from(Product.class);
        
        // Build predicates based on search criteria
        List<Predicate> predicates = new ArrayList<>();
        
        // Filter by name
        if (StringUtils.hasText(searchDto.getKeyword())) {
            predicates.add(cb.like(cb.lower(root.get("name")), 
                    "%" + searchDto.getKeyword().toLowerCase() + "%"));
        }
        
        // Filter by category ID
        if (searchDto.getCategoryId() != null) {
            predicates.add(cb.equal(root.get("category").get("id"), searchDto.getCategoryId()));
        }
        
        // Filter by brand
        if (StringUtils.hasText(searchDto.getBrand())) {
            predicates.add(cb.equal(cb.lower(root.get("brand")), 
                    searchDto.getBrand().toLowerCase()));
        }
        
        // Filter by price range
        if (searchDto.getMinPrice() != null) {
            // Join with price entity and compare
            predicates.add(cb.greaterThanOrEqualTo(root.join("prices").get("amount"), 
                    searchDto.getMinPrice()));
        }
        
        if (searchDto.getMaxPrice() != null) {
            // Join with price entity and compare
            predicates.add(cb.lessThanOrEqualTo(root.join("prices").get("amount"), 
                    searchDto.getMaxPrice()));
        }
        
        // Filter by status (default to ACTIVE if not specified)
        String status = StringUtils.hasText(searchDto.getStatus()) ? 
                searchDto.getStatus() : "ACTIVE";
        predicates.add(cb.equal(root.get("status"), status));
        
        // Combine all predicates with AND
        query.where(cb.and(predicates.toArray(new Predicate[0])));
        
        // Apply sorting if specified
        if (StringUtils.hasText(searchDto.getSortBy())) {
            if ("desc".equalsIgnoreCase(searchDto.getSortDirection())) {
                query.orderBy(cb.desc(root.get(searchDto.getSortBy())));
            } else {
                query.orderBy(cb.asc(root.get(searchDto.getSortBy())));
            }
        } else {
            // Default sort by name ascending
            query.orderBy(cb.asc(root.get("name")));
        }
        
        // Execute query with pagination if specified
        TypedQuery<Product> typedQuery = entityManager.createQuery(query);
        
        if (searchDto.getLimit() != null && searchDto.getLimit() > 0) {
            typedQuery.setMaxResults(searchDto.getLimit());
            
            if (searchDto.getOffset() != null && searchDto.getOffset() > 0) {
                typedQuery.setFirstResult(searchDto.getOffset());
            }
        }
        
        List<Product> products = typedQuery.getResultList();
        
        // Map entities to DTOs and return
        List<ProductDto> result = products.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        logger.info("Found {} products matching search criteria", result.size());
        return result;
    }

    /**
     * Search products by keyword in name or description.
     * 
     * @param keyword The search keyword
     * @return List of matching product DTOs
     */
    @Transactional(readOnly = true)
    public List<ProductDto> searchByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        
        logger.debug("Searching products by keyword: {}", keyword);

        // Create specification for complex search
        Specification<Product> spec = (root, query, cb) -> {
            String likePattern = "%" + keyword.toLowerCase() + "%";
            
            return cb.or(
                cb.like(cb.lower(root.get("name")), likePattern),
                cb.like(cb.lower(root.get("description")), likePattern),
                cb.like(cb.lower(root.get("sku")), likePattern)
            );
        };

        List<Product> products = productRepository.findAll(spec);
        
        // Map entities to DTOs
        List<ProductDto> result = products.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        logger.info("Found {} products matching keyword: {}", result.size(), keyword);
        return result;
    }

    /**
     * Search products by category ID.
     * 
     * @param categoryId The ID of the category
     * @return List of products in the category
     */
    @Transactional(readOnly = true)
    public List<ProductDto> searchByCategory(Long categoryId) {
        if (categoryId == null) {
            return Collections.emptyList();
        }
        
        logger.debug("Searching products by category ID: {}", categoryId);
        
        // Using criteria API for more flexibility
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> query = cb.createQuery(Product.class);
        Root<Product> root = query.from(Product.class);
        
        // Join with category and filter by ID
        query.where(cb.equal(root.get("category").get("id"), categoryId));
        
        // Default ordering
        query.orderBy(cb.asc(root.get("name")));
        
        List<Product> products = entityManager.createQuery(query).getResultList();
        
        // Map entities to DTOs
        List<ProductDto> result = products.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        logger.info("Found {} products in category ID: {}", result.size(), categoryId);
        return result;
    }

    /**
     * Search products by price range.
     * 
     * @param minPrice The minimum price (inclusive), can be null
     * @param maxPrice The maximum price (inclusive), can be null
     * @return List of products in the specified price range
     */
    @Transactional(readOnly = true)
    public List<ProductDto> searchByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        // Validate at least one parameter is provided
        if (minPrice == null && maxPrice == null) {
            throw new IllegalArgumentException("At least one price range parameter must be provided");
        }
        
        logger.debug("Searching products by price range: min={}, max={}", minPrice, maxPrice);
        
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Product> query = cb.createQuery(Product.class);
        Root<Product> root = query.from(Product.class);
        
        List<Predicate> predicates = new ArrayList<>();
        
        // Add min price condition if provided
        if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.join("prices").get("amount"), minPrice));
        }
        
        // Add max price condition if provided
        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(root.join("prices").get("amount"), maxPrice));
        }
        
        // Only active products
        predicates.add(cb.equal(root.get("status"), "ACTIVE"));
        
        query.where(cb.and(predicates.toArray(new Predicate[0])));
        query.orderBy(cb.asc(root.join("prices").get("amount")));
        
        // Remove duplicates that might result from join
        query.distinct(true);
        
        List<Product> products = entityManager.createQuery(query).getResultList();
        
        // Map entities to DTOs
        List<ProductDto> result = products.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        logger.info("Found {} products in price range: min={}, max={}", 
                result.size(), minPrice, maxPrice);
        return result;
    }

    /**
     * Get popular products based on view count or other popularity metrics.
     * 
     * @param limit Maximum number of products to return
     * @return List of popular products
     */
    @Transactional(readOnly = true)
    public List<ProductDto> getPopularProducts(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10; // Default limit
        }
        
        logger.debug("Fetching {} popular products", limit);
        
        // FIXME: This is a simplified implementation that doesn't use actual popularity metrics
        // In a real application, this would use view counts, order counts, ratings, etc.
        
        // For now, we'll use the newest products as a placeholder for "popular"
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> popularProductsPage = productRepository.findAll(pageable);
        
        List<ProductDto> result = popularProductsPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        logger.info("Fetched {} popular products", result.size());
        
        // TODO: Implement proper popularity algorithm based on view counts, purchase frequency, etc.
        
        return result;
    }
    
    // TODO: Add method to search products by tags
    
    // TODO: Add method to search products with specific attributes
    
    // TODO: Implement full-text search capability for better keyword matching
}