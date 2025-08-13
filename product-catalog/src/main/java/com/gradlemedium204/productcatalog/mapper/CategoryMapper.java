package com.gradlemedium204.productcatalog.mapper;

import com.gradlemedium204.productcatalog.model.Category;
import com.gradlemedium204.productcatalog.dto.CategoryDto;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Category entity and CategoryDto.
 * This class provides methods to transform Category entity objects to DTOs and vice versa,
 * with special handling for hierarchical structures.
 */
public class CategoryMapper {

    /**
     * Converts a Category entity to a CategoryDto.
     * Maps basic properties without handling subcategories to avoid circular references.
     *
     * @param category The Category entity to convert
     * @return The converted CategoryDto, or null if input is null
     */
    public CategoryDto toDto(Category category) {
        if (category == null) {
            return null;
        }

        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());
        dto.setLevel(category.getLevel());
        dto.setSortOrder(category.getSortOrder());
        dto.setIsActive(category.getIsActive());
        
        // Set parent category ID if parent exists
        if (category.getParentCategory() != null) {
            dto.setParentCategoryId(category.getParentCategory().getId());
        }
        
        // Map audit fields from BaseEntity
        dto.setCreatedAt(category.getCreatedAt());
        dto.setUpdatedAt(category.getUpdatedAt());

        return dto;
    }

    /**
     * Converts a CategoryDto to a Category entity.
     * This method does not handle the parent-child relationships to avoid circular references.
     *
     * @param categoryDto The CategoryDto to convert
     * @return The converted Category entity, or null if input is null
     */
    public Category toEntity(CategoryDto categoryDto) {
        if (categoryDto == null) {
            return null;
        }

        Category category = new Category();
        category.setId(categoryDto.getId());
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());
        category.setLevel(categoryDto.getLevel());
        category.setSortOrder(categoryDto.getSortOrder());
        category.setIsActive(categoryDto.getIsActive());
        
        // Parent category needs to be set separately after the parent entity is loaded
        // This is typically done in the service layer

        return category;
    }

    /**
     * Converts a list of Category entities to a list of CategoryDto objects.
     *
     * @param categories The list of Category entities to convert
     * @return A list of converted CategoryDto objects
     */
    public List<CategoryDto> toDtoList(List<Category> categories) {
        if (categories == null || categories.isEmpty()) {
            return Collections.emptyList();
        }

        return categories.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts a Category entity to CategoryDto with its full hierarchy of subcategories.
     * This method recursively maps the subcategories to create a complete tree structure.
     *
     * @param category The Category entity to convert with its hierarchy
     * @return The CategoryDto with subcategory hierarchy
     */
    public CategoryDto toDtoWithHierarchy(Category category) {
        if (category == null) {
            return null;
        }

        // Map the base category information
        CategoryDto dto = toDto(category);
        
        // Recursively map subcategories
        if (category.hasSubCategories()) {
            List<CategoryDto> subCategoryDtos = new ArrayList<>();
            
            for (Category subCategory : category.getSubCategories()) {
                // Avoid infinite loops by checking for circular references
                if (subCategory.getId() != category.getId()) {
                    CategoryDto subCategoryDto = toDtoWithHierarchy(subCategory);
                    subCategoryDtos.add(subCategoryDto);
                } else {
                    // FIXME: Handle circular reference case properly
                    // Currently just skipping to avoid stack overflow
                }
            }
            
            dto.setSubCategories(subCategoryDtos);
        }
        
        return dto;
    }

    /**
     * Converts a list of root categories to a full hierarchical tree of DTOs.
     * This is useful for building complete category trees from the database.
     *
     * @param rootCategories List of root level categories (no parent)
     * @return List of CategoryDto objects with complete hierarchies
     */
    public List<CategoryDto> toDtoTreeFromRoots(List<Category> rootCategories) {
        if (rootCategories == null || rootCategories.isEmpty()) {
            return Collections.emptyList();
        }
        
        return rootCategories.stream()
                .map(this::toDtoWithHierarchy)
                .collect(Collectors.toList());
    }

    /**
     * Merges a subcategory into the parent-child hierarchy.
     * This helper method is useful when incrementally building a category tree.
     *
     * @param parentDto The parent category DTO
     * @param childCategory The child category entity to be added
     * @return The updated parent CategoryDto with the child added
     */
    public CategoryDto mergeSubcategory(CategoryDto parentDto, Category childCategory) {
        if (parentDto == null || childCategory == null) {
            return parentDto;
        }
        
        CategoryDto childDto = toDto(childCategory);
        parentDto.addSubCategory(childDto);
        
        return parentDto;
    }

    // TODO: Implement batch processing methods for large category hierarchies
    
    // TODO: Add method to handle category hierarchy with depth limit to avoid excessive nesting
    
    // FIXME: Current implementation might cause performance issues with very large hierarchies
}