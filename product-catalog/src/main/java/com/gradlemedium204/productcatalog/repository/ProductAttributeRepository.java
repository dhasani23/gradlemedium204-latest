package com.gradlemedium204.productcatalog.repository;

import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.model.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for product attribute data access operations.
 * This repository provides methods to query and manage product attributes.
 * 
 * @see ProductAttribute
 */
@Repository
public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {
    
    /**
     * Find all attributes associated with a specific product.
     * 
     * @param product The product entity whose attributes to retrieve
     * @return List of product attributes for the specified product
     */
    List<ProductAttribute> findByProduct(Product product);
    
    /**
     * Find all attributes with a specific attribute name across all products.
     * This is useful for querying products with common attributes.
     * 
     * @param attributeName The name of the attribute to search for
     * @return List of product attributes with the specified name
     */
    List<ProductAttribute> findByAttributeName(String attributeName);
    
    /**
     * Find all attributes marked as searchable across all products.
     * Searchable attributes can be used for advanced product search functionality.
     * 
     * @return List of all searchable product attributes
     */
    List<ProductAttribute> findByIsSearchableTrue();
    
    /**
     * Find all attributes marked as filterable across all products.
     * Filterable attributes can be used for product filtering in UI components.
     * 
     * @return List of all filterable product attributes
     */
    List<ProductAttribute> findByIsFilterableTrue();
    
    // TODO: Add method to find attributes by both product and attribute name
    
    // TODO: Add method for full text search in attribute values
    
    // FIXME: Consider adding pagination support for queries that might return large result sets
}