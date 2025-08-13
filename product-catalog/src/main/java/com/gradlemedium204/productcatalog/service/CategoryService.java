package com.gradlemedium204.productcatalog.service;

import com.gradlemedium204.productcatalog.dto.CategoryDto;
import com.gradlemedium204.productcatalog.mapper.CategoryMapper;
import com.gradlemedium204.productcatalog.model.Category;
import com.gradlemedium204.productcatalog.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for category management and hierarchical operations.
 * This class provides business logic for creating, updating, and retrieving categories,
 * as well as handling hierarchical relationships between categories.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    /**
     * Constructor for dependency injection.
     *
     * @param categoryRepository Repository for category data access
     * @param categoryMapper Mapper for category entity to DTO conversion
     */
    @Autowired
    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    /**
     * Creates a new category.
     *
     * @param categoryDto The category data transfer object containing category information
     * @return CategoryDto representing the newly created category
     */
    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) {
        // Convert DTO to entity
        Category category = categoryMapper.toEntity(categoryDto);
        
        // Handle parent category if specified
        if (categoryDto.getParentId() != null) {
            Category parentCategory = categoryRepository.findById(categoryDto.getParentId())
                .orElseThrow(() -> new RuntimeException("Parent category not found"));
            category.setParentCategory(parentCategory);
        }
        
        // Set default values if not provided
        if (category.getIsActive() == null) {
            category.setIsActive(true);
        }
        
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        
        // Save the category
        Category savedCategory = categoryRepository.save(category);
        
        // Convert entity back to DTO
        return categoryMapper.toDto(savedCategory);
    }

    /**
     * Updates an existing category.
     *
     * @param id The ID of the category to update
     * @param categoryDto The category data transfer object containing updated information
     * @return CategoryDto representing the updated category
     */
    @Transactional
    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {
        // Find the existing category
        Category existingCategory = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        // Update fields from DTO
        existingCategory.setName(categoryDto.getName());
        existingCategory.setDescription(categoryDto.getDescription());
        existingCategory.setIsActive(categoryDto.getIsActive());
        existingCategory.setSortOrder(categoryDto.getSortOrder());
        
        // Handle parent category update if specified
        if (categoryDto.getParentId() != null) {
            // Prevent cyclic dependencies - a category can't be its own parent
            if (categoryDto.getParentId().equals(id)) {
                throw new RuntimeException("A category cannot be its own parent");
            }
            
            // Make sure we're not creating a cycle in the hierarchy
            if (wouldCreateHierarchyCycle(id, categoryDto.getParentId())) {
                throw new RuntimeException("Operation would create a cycle in category hierarchy");
            }
            
            Category newParentCategory = categoryRepository.findById(categoryDto.getParentId())
                .orElseThrow(() -> new RuntimeException("Parent category not found"));
            existingCategory.setParentCategory(newParentCategory);
        } else {
            // If parentId is null, this is now a root category
            existingCategory.setParentCategory(null);
            existingCategory.setLevel(1);
        }
        
        // Save the updated category
        Category updatedCategory = categoryRepository.save(existingCategory);
        
        // Update level for all subcategories recursively
        updateChildLevels(updatedCategory);
        
        // Convert entity back to DTO
        return categoryMapper.toDto(updatedCategory);
    }

    /**
     * Recursively updates the level for all child categories when a parent's level changes.
     *
     * @param parentCategory The parent category whose children need level updates
     */
    private void updateChildLevels(Category parentCategory) {
        List<Category> children = categoryRepository.findByParentCategory(parentCategory);
        
        for (Category child : children) {
            child.setLevel(parentCategory.getLevel() + 1);
            categoryRepository.save(child);
            
            // Recursively update the child's children
            updateChildLevels(child);
        }
    }

    /**
     * Checks if updating a category's parent would create a cycle in the hierarchy.
     *
     * @param categoryId The ID of the category being updated
     * @param newParentId The ID of the potential new parent category
     * @return true if setting newParentId as the parent would create a cycle, false otherwise
     */
    private boolean wouldCreateHierarchyCycle(Long categoryId, Long newParentId) {
        // If the new parent is null, it can't create a cycle
        if (newParentId == null) {
            return false;
        }
        
        // If the category itself is the new parent, it would create a cycle
        if (categoryId.equals(newParentId)) {
            return true;
        }
        
        // Check if any ancestor of the new parent is the category itself
        Long currentParentId = newParentId;
        while (currentParentId != null) {
            Category currentParent = categoryRepository.findById(currentParentId).orElse(null);
            if (currentParent == null) {
                break;
            }
            
            Category parentOfCurrentParent = currentParent.getParentCategory();
            if (parentOfCurrentParent == null) {
                break;
            }
            
            Long parentOfCurrentParentId = parentOfCurrentParent.getId();
            if (categoryId.equals(parentOfCurrentParentId)) {
                return true;
            }
            
            currentParentId = parentOfCurrentParentId;
        }
        
        return false;
    }

    /**
     * Gets a category by its ID.
     *
     * @param id The ID of the category to retrieve
     * @return CategoryDto representing the found category
     */
    public CategoryDto getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        return categoryMapper.toDto(category);
    }

    /**
     * Gets all root categories (categories without a parent).
     *
     * @return List of root category DTOs
     */
    public List<CategoryDto> getRootCategories() {
        List<Category> rootCategories = categoryRepository.findByParentCategoryIsNull();
        return rootCategories.stream()
            .map(categoryMapper::toDto)
            .collect(Collectors.toList());
    }

    /**
     * Gets all subcategories for a given parent category.
     *
     * @param parentId The ID of the parent category
     * @return List of subcategory DTOs
     */
    public List<CategoryDto> getSubCategories(Long parentId) {
        Category parentCategory = categoryRepository.findById(parentId)
            .orElseThrow(() -> new RuntimeException("Parent category not found"));
        
        List<Category> subCategories = categoryRepository.findByParentCategory(parentCategory);
        return subCategories.stream()
            .map(categoryMapper::toDto)
            .collect(Collectors.toList());
    }

    /**
     * Gets the full category hierarchy for a specific category.
     * This includes the category itself, its ancestors, and optionally its descendants.
     *
     * @param categoryId The ID of the category
     * @return List of CategoryDto objects representing the hierarchy
     */
    public List<CategoryDto> getCategoryHierarchy(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        List<CategoryDto> hierarchy = new ArrayList<>();
        
        // Add ancestors (from root to the category's parent)
        List<CategoryDto> ancestors = getAncestorCategories(category);
        hierarchy.addAll(ancestors);
        
        // Add the category itself
        hierarchy.add(categoryMapper.toDto(category));
        
        // TODO: Optionally add descendants for a complete tree view
        
        return hierarchy;
    }
    
    /**
     * Helper method to get all ancestors of a category from root to immediate parent.
     *
     * @param category The category whose ancestors to retrieve
     * @return List of ancestor category DTOs ordered from root to immediate parent
     */
    private List<CategoryDto> getAncestorCategories(Category category) {
        List<CategoryDto> ancestors = new ArrayList<>();
        
        // Start with the immediate parent and traverse up the hierarchy
        Category currentParent = category.getParentCategory();
        while (currentParent != null) {
            // Add at beginning to maintain root->parent order
            ancestors.add(0, categoryMapper.toDto(currentParent));
            currentParent = currentParent.getParentCategory();
        }
        
        return ancestors;
    }

    /**
     * Gets all categories.
     *
     * @return List of all category DTOs
     */
    public List<CategoryDto> getAllCategories() {
        List<Category> allCategories = categoryRepository.findAll();
        return allCategories.stream()
            .map(categoryMapper::toDto)
            .collect(Collectors.toList());
    }

    /**
     * Deletes a category by ID.
     * This will fail if the category has child categories or associated products.
     *
     * @param id The ID of the category to delete
     */
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        // Check if the category has subcategories
        if (category.hasSubCategories()) {
            throw new RuntimeException("Cannot delete category with subcategories. Delete subcategories first.");
        }
        
        // TODO: Check if category has associated products and handle accordingly
        
        categoryRepository.delete(category);
    }
    
    /**
     * Changes the active status of a category.
     *
     * @param id The ID of the category
     * @param isActive The active status to set
     * @return CategoryDto representing the updated category
     */
    @Transactional
    public CategoryDto changeCategoryActiveStatus(Long id, Boolean isActive) {
        Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Category not found"));
        
        category.setIsActive(isActive);
        Category updatedCategory = categoryRepository.save(category);
        
        return categoryMapper.toDto(updatedCategory);
    }
    
    // FIXME: Consider implementing bulk operations for performance when dealing with large category hierarchies
}