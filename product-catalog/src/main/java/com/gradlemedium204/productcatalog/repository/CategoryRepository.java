package com.gradlemedium204.productcatalog.repository;

import com.gradlemedium204.productcatalog.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for category data access operations.
 * Provides database operations for {@link Category} entities with specialized 
 * query methods for hierarchical category structure navigation.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Finds all root categories (categories without a parent).
     * These categories form the top level of the category hierarchy.
     *
     * @return List of root categories
     */
    List<Category> findByParentCategoryIsNull();
    
    /**
     * Finds all subcategories for a given parent category.
     * This method enables traversal of the category hierarchy.
     *
     * @param parentCategory The parent category whose children to find
     * @return List of subcategories under the specified parent
     */
    List<Category> findByParentCategory(Category parentCategory);
    
    /**
     * Finds all active categories.
     * This is useful for filtering out inactive/disabled categories.
     *
     * @return List of active categories
     */
    List<Category> findByIsActiveTrue();
    
    /**
     * Finds all categories at a specific hierarchical level.
     * Level 1 represents root categories, level 2 their direct children, and so on.
     *
     * @param level The hierarchy level to search for
     * @return List of categories at the specified level
     */
    List<Category> findByLevel(Integer level);
    
    // TODO: Add method for finding categories by name pattern
    
    // FIXME: Consider adding caching for frequently accessed categories to improve performance
}