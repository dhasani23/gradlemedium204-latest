package com.gradlemedium204.productcatalog.repository;

import com.gradlemedium204.productcatalog.model.Category;
import com.gradlemedium204.productcatalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for product data access operations.
 * Provides methods to query the product database based on various criteria.
 * 
 * @author gradlemedium204
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    /**
     * Find a product by its unique SKU (Stock Keeping Unit).
     * 
     * @param sku the product SKU
     * @return an Optional containing the product if found, empty otherwise
     */
    Optional<Product> findBySku(String sku);
    
    /**
     * Find all products belonging to a specific category.
     * 
     * @param category the category to search for
     * @return a list of products in the specified category
     */
    List<Product> findByCategory(Category category);
    
    /**
     * Find products with names containing the specified text (case insensitive).
     * This method can be used for product search functionality.
     * 
     * @param name the text to search for in product names
     * @return a list of products matching the search criteria
     */
    List<Product> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find products with a specific status (e.g., ACTIVE, INACTIVE, DISCONTINUED).
     * 
     * @param status the product status to filter by
     * @return a list of products with the specified status
     */
    List<Product> findByStatus(String status);
    
    /**
     * Find products from a specific brand.
     * 
     * @param brand the brand name to filter by
     * @return a list of products from the specified brand
     */
    List<Product> findByBrand(String brand);
    
    // TODO: Add method to find products by price range
    
    // TODO: Add method to find products with specific tags
    
    // FIXME: Consider adding pagination support for large result sets
}