package com.gradlemedium204.productcatalog.repository;

import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.model.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for product image data access operations.
 * Provides methods for querying and managing product images in the database.
 * 
 * This repository extends JpaRepository to inherit basic CRUD operations and
 * adds custom query methods for specific product image retrieval needs.
 */
@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    
    /**
     * Find all images associated with a specific product.
     * Results are typically ordered by sortOrder if available in the query.
     *
     * @param product the product whose images to find
     * @return list of product images for the specified product
     */
    List<ProductImage> findByProduct(Product product);
    
    /**
     * Find the primary image for a specific product.
     * Each product should have at most one primary image.
     *
     * @param product the product whose primary image to find
     * @return optional containing the primary image if found, empty otherwise
     */
    Optional<ProductImage> findByProductAndIsPrimaryTrue(Product product);
    
    /**
     * Find all images with a specific image type (e.g., THUMBNAIL, MEDIUM, LARGE).
     * Useful for retrieving all images of a certain resolution or purpose.
     *
     * @param imageType the type of images to find
     * @return list of product images matching the specified type
     */
    List<ProductImage> findByImageType(String imageType);
    
    /**
     * Find all images for a product with a specific image type.
     * 
     * @param product the product whose images to find
     * @param imageType the type of images to find
     * @return list of product images for the specified product and type
     */
    List<ProductImage> findByProductAndImageType(Product product, String imageType);
    
    /**
     * Count the number of images associated with a specific product.
     *
     * @param product the product to count images for
     * @return the number of images for the product
     */
    long countByProduct(Product product);
    
    /**
     * Delete all images associated with a specific product.
     * Useful when a product is being removed from the catalog.
     *
     * @param product the product whose images to delete
     */
    void deleteByProduct(Product product);
    
    /**
     * Find images with sort order less than or equal to the given value.
     * Useful for retrieving only the top N displayed images.
     * 
     * @param sortOrder the maximum sort order value
     * @return list of product images with sort order <= the specified value
     */
    List<ProductImage> findBySortOrderLessThanEqual(Integer sortOrder);
    
    /**
     * TODO: Consider adding a method to find images that need reprocessing or optimization
     */
    
    /**
     * FIXME: Add support for bulk image operations for performance optimization
     */
}