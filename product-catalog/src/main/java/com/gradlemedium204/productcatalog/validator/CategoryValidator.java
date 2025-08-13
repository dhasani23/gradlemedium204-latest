package com.gradlemedium204.productcatalog.validator;

import com.gradlemedium204.common.exception.ValidationException;
import com.gradlemedium204.productcatalog.dto.CategoryDto;
import com.gradlemedium204.productcatalog.model.Category;
import com.gradlemedium204.productcatalog.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Validator class for category data validation.
 * Provides methods for validating different aspects of category information
 * to ensure data integrity and business rules compliance.
 */
@Component
public class CategoryValidator {

    @Autowired
    private CategoryRepository categoryRepository;

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_HIERARCHY_DEPTH = 5;

    /**
     * Validates all aspects of a category data transfer object.
     * This is the main validation method that delegates to specific validation methods.
     *
     * @param categoryDto The category data to validate
     * @throws ValidationException if validation fails
     */
    public void validateCategory(CategoryDto categoryDto) throws ValidationException {
        if (categoryDto == null) {
            throw new ValidationException("Category data cannot be null");
        }

        validateCategoryName(categoryDto.getName());
        
        // Only validate parent category if one is specified
        if (categoryDto.getParentCategoryId() != null) {
            validateParentCategory(categoryDto.getParentCategoryId());
            
            // Validate circular dependency only if we have both IDs
            if (categoryDto.getId() != null) {
                validateCircularDependency(categoryDto.getId(), categoryDto.getParentCategoryId());
            }
        }

        // If level is provided, validate it, otherwise it will be set during save
        if (categoryDto.getLevel() != null) {
            validateCategoryLevel(categoryDto.getLevel());
        }
    }

    /**
     * Validates the category name.
     * Name must not be null, empty, and must not exceed maximum length.
     *
     * @param name The category name to validate
     * @throws ValidationException if validation fails
     */
    public void validateCategoryName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw ValidationException.forField(
                "Category name validation failed", 
                "name", 
                name, 
                "Category name cannot be empty"
            );
        }
        
        if (name.length() > MAX_NAME_LENGTH) {
            throw ValidationException.forField(
                "Category name validation failed", 
                "name", 
                name, 
                "Category name cannot exceed " + MAX_NAME_LENGTH + " characters"
            );
        }
        
        // TODO: Add validation for special characters or patterns if needed
    }

    /**
     * Validates that a parent category exists in the database.
     *
     * @param parentCategoryId The ID of the parent category
     * @throws ValidationException if validation fails
     */
    public void validateParentCategory(Long parentCategoryId) throws ValidationException {
        if (parentCategoryId == null) {
            return; // No parent category is a valid state (root category)
        }
        
        Optional<Category> parentCategory = categoryRepository.findById(parentCategoryId);
        if (!parentCategory.isPresent()) {
            throw ValidationException.forField(
                "Parent category validation failed",
                "parentCategoryId",
                parentCategoryId,
                "Parent category does not exist"
            );
        }
        
        // FIXME: Check if parent category is active before allowing it as a parent
    }

    /**
     * Validates the category level in the hierarchy.
     * Level must be a positive number and not exceed the maximum hierarchy depth.
     *
     * @param level The category level to validate
     * @throws ValidationException if validation fails
     */
    public void validateCategoryLevel(Integer level) throws ValidationException {
        if (level == null) {
            throw ValidationException.forField(
                "Category level validation failed",
                "level",
                level,
                "Category level cannot be null"
            );
        }
        
        if (level < 1) {
            throw ValidationException.forField(
                "Category level validation failed",
                "level",
                level,
                "Category level must be at least 1"
            );
        }
        
        if (level > MAX_HIERARCHY_DEPTH) {
            throw ValidationException.forField(
                "Category level validation failed",
                "level",
                level,
                "Category level cannot exceed " + MAX_HIERARCHY_DEPTH + " (too deep in hierarchy)"
            );
        }
    }

    /**
     * Validates that there is no circular dependency in the category hierarchy.
     * A category cannot be its own ancestor.
     *
     * @param categoryId The ID of the category being validated
     * @param parentCategoryId The ID of the proposed parent category
     * @throws ValidationException if validation fails
     */
    public void validateCircularDependency(Long categoryId, Long parentCategoryId) throws ValidationException {
        if (categoryId == null || parentCategoryId == null) {
            return; // Cannot check circular dependency without both IDs
        }
        
        // Check if category and parent are the same
        if (categoryId.equals(parentCategoryId)) {
            throw ValidationException.forField(
                "Circular dependency validation failed",
                "parentCategoryId",
                parentCategoryId,
                "A category cannot be its own parent"
            );
        }
        
        // Check for circular dependencies in the hierarchy
        Set<Long> ancestorIds = new HashSet<>();
        Long currentParentId = parentCategoryId;
        
        while (currentParentId != null) {
            // If we've seen this ID before, we have a loop
            if (!ancestorIds.add(currentParentId)) {
                throw ValidationException.forField(
                    "Circular dependency validation failed",
                    "parentCategoryId",
                    parentCategoryId,
                    "Circular dependency detected in category hierarchy"
                );
            }
            
            // If any ancestor is the category itself, we have a circular dependency
            if (currentParentId.equals(categoryId)) {
                throw ValidationException.forField(
                    "Circular dependency validation failed",
                    "parentCategoryId",
                    parentCategoryId,
                    "Category cannot be an ancestor of itself"
                );
            }
            
            // Move up the hierarchy
            Optional<Category> parentCategory = categoryRepository.findById(currentParentId);
            if (parentCategory.isPresent() && parentCategory.get().getParentCategory() != null) {
                currentParentId = parentCategory.get().getParentCategory().getId();
            } else {
                currentParentId = null; // Reached the top of the hierarchy
            }
        }
    }
}