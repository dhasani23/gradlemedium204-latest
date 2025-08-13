package com.gradlemedium204.productcatalog.dto;

import com.gradlemedium204.common.dto.BaseDto;

import java.util.ArrayList;
import java.util.List;

/**
 * Data transfer object for category information
 * Represents product categories with hierarchical structure
 */
public class CategoryDto extends BaseDto {

    private static final long serialVersionUID = 1L;

    /**
     * Category name
     */
    private String name;

    /**
     * Category description
     */
    private String description;

    /**
     * Parent category identifier
     */
    private Long parentCategoryId;

    /**
     * Category level in hierarchy
     */
    private Integer level;

    /**
     * Sort order for display purposes
     */
    private Integer sortOrder;

    /**
     * Active status flag
     */
    private Boolean isActive;

    /**
     * List of subcategories belonging to this category
     */
    private List<CategoryDto> subCategories;

    /**
     * Default constructor
     */
    public CategoryDto() {
        this.subCategories = new ArrayList<>();
        this.isActive = true;
    }

    /**
     * Constructor with id
     * @param id The category identifier
     */
    public CategoryDto(Long id) {
        super(id);
        this.subCategories = new ArrayList<>();
        this.isActive = true;
    }

    /**
     * Constructor with basic fields
     * 
     * @param id The category identifier
     * @param name The category name
     * @param description The category description
     */
    public CategoryDto(Long id, String name, String description) {
        super(id);
        this.name = name;
        this.description = description;
        this.subCategories = new ArrayList<>();
        this.isActive = true;
    }

    /**
     * Get category name
     * @return The category name
     */
    public String getName() {
        return name;
    }

    /**
     * Set category name
     * @param name The category name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Get category description
     * @return The category description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Set category description
     * @param description The category description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Get parent category identifier
     * @return The parent category identifier
     */
    public Long getParentCategoryId() {
        return parentCategoryId;
    }

    /**
     * Set parent category identifier
     * @param parentCategoryId The parent category identifier
     */
    public void setParentCategoryId(Long parentCategoryId) {
        this.parentCategoryId = parentCategoryId;
    }

    /**
     * Get parent ID (alias for getParentCategoryId)
     * @return The parent category identifier
     */
    public Long getParentId() {
        return getParentCategoryId();
    }

    /**
     * Set parent ID (alias for setParentCategoryId)
     * @param parentId The parent category identifier
     */
    public void setParentId(Long parentId) {
        setParentCategoryId(parentId);
    }

    /**
     * Get category level in hierarchy
     * @return The category level
     */
    public Integer getLevel() {
        return level;
    }

    /**
     * Set category level in hierarchy
     * @param level The category level
     */
    public void setLevel(Integer level) {
        this.level = level;
    }

    /**
     * Get sort order
     * @return The sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * Set sort order
     * @param sortOrder The sort order
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * Get active status
     * @return The active status
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Set active status
     * @param isActive The active status
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Get subcategories
     * @return List of subcategories
     */
    public List<CategoryDto> getSubCategories() {
        return subCategories;
    }

    /**
     * Set subcategories
     * @param subCategories List of subcategories
     */
    public void setSubCategories(List<CategoryDto> subCategories) {
        this.subCategories = subCategories;
    }

    /**
     * Add a subcategory to this category
     * @param subCategory The subcategory to add
     * @return True if the subcategory was added successfully
     */
    public boolean addSubCategory(CategoryDto subCategory) {
        // Set parent category ID and level for the subcategory
        if (subCategory != null) {
            subCategory.setParentCategoryId(this.getId());
            subCategory.setLevel((this.getLevel() != null) ? this.getLevel() + 1 : 1);
            return this.subCategories.add(subCategory);
        }
        return false;
    }

    /**
     * Remove a subcategory from this category
     * @param subCategory The subcategory to remove
     * @return True if the subcategory was removed successfully
     */
    public boolean removeSubCategory(CategoryDto subCategory) {
        return this.subCategories.remove(subCategory);
    }

    /**
     * Checks if this category has any subcategories
     * @return True if the category has at least one subcategory
     */
    public boolean hasSubCategories() {
        return this.subCategories != null && !this.subCategories.isEmpty();
    }

    @Override
    public String toString() {
        return "CategoryDto{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", parentCategoryId=" + parentCategoryId +
                ", level=" + level +
                ", sortOrder=" + sortOrder +
                ", isActive=" + isActive +
                ", subCategoriesCount=" + (subCategories != null ? subCategories.size() : 0) +
                '}';
    }

    // TODO: Consider adding validation methods for category data
    
    // FIXME: Circular reference in toString() can cause stack overflow if categories have circular parent-child relationships
}