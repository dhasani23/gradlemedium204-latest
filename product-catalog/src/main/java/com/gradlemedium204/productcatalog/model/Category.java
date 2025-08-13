package com.gradlemedium204.productcatalog.model;

import com.gradlemedium204.common.entity.BaseEntity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.util.ArrayList;
import java.util.List;

/**
 * Category entity representing product categories with hierarchical structure.
 * This class models the product categorization system with support for nested categories
 * and maintains a tree-like structure where each category can have a parent and multiple children.
 */
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_category_id")
    private Category parentCategory;

    @OneToMany(mappedBy = "parentCategory", fetch = FetchType.LAZY)
    private List<Category> subCategories = new ArrayList<>();

    @Column(name = "level")
    private Integer level;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "is_active")
    private Boolean isActive;

    /**
     * Default constructor
     */
    public Category() {
        this.isActive = true;
        this.level = 1;
        this.sortOrder = 0;
    }

    /**
     * Constructor with name
     * 
     * @param name The category name
     */
    public Category(String name) {
        this();
        this.name = name;
    }

    /**
     * Constructor with name and description
     * 
     * @param name The category name
     * @param description The category description
     */
    public Category(String name, String description) {
        this(name);
        this.description = description;
    }

    /**
     * Gets the category ID
     * 
     * @return The unique category identifier
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Sets the category ID
     * 
     * @param id The unique category identifier to set
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Gets the category name
     * 
     * @return The category name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the category name
     * 
     * @param name The category name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the category description
     * 
     * @return The category description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the category description
     * 
     * @param description The category description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the parent category
     * 
     * @return The parent category
     */
    public Category getParentCategory() {
        return parentCategory;
    }

    /**
     * Sets the parent category and updates the level accordingly
     * 
     * @param parentCategory The parent category to set
     */
    public void setParentCategory(Category parentCategory) {
        this.parentCategory = parentCategory;
        
        // Update the level based on the parent's level
        if (parentCategory != null) {
            this.level = parentCategory.getLevel() + 1;
        } else {
            this.level = 1;  // Root level
        }
    }

    /**
     * Gets the sub-categories
     * 
     * @return List of sub-categories
     */
    public List<Category> getSubCategories() {
        return subCategories;
    }

    /**
     * Sets the sub-categories list
     * 
     * @param subCategories List of sub-categories to set
     */
    public void setSubCategories(List<Category> subCategories) {
        this.subCategories = subCategories;
    }

    /**
     * Adds a subcategory to this category
     * 
     * @param subCategory The subcategory to add
     */
    public void addSubCategory(Category subCategory) {
        if (subCategory == null) {
            return;
        }
        
        if (this.subCategories == null) {
            this.subCategories = new ArrayList<>();
        }
        
        // Set this category as the parent of the subcategory
        subCategory.setParentCategory(this);
        this.subCategories.add(subCategory);
    }

    /**
     * Gets the category level in hierarchy
     * 
     * @return The category level
     */
    public Integer getLevel() {
        return level;
    }

    /**
     * Sets the category level in hierarchy
     * 
     * @param level The category level to set
     */
    public void setLevel(Integer level) {
        this.level = level;
    }

    /**
     * Gets the sort order for display
     * 
     * @return The sort order
     */
    public Integer getSortOrder() {
        return sortOrder;
    }

    /**
     * Sets the sort order for display
     * 
     * @param sortOrder The sort order to set
     */
    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * Gets the active status of the category
     * 
     * @return True if the category is active, false otherwise
     */
    public Boolean getIsActive() {
        return isActive;
    }

    /**
     * Sets the active status of the category
     * 
     * @param isActive The active status to set
     */
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Checks if this is a root category (no parent)
     * 
     * @return True if this is a root category, false otherwise
     */
    @Transient
    public boolean isRootCategory() {
        return parentCategory == null;
    }

    /**
     * Checks if this category has any subcategories
     * 
     * @return True if this category has subcategories, false otherwise
     */
    @Transient
    public boolean hasSubCategories() {
        return subCategories != null && !subCategories.isEmpty();
    }

    /**
     * Returns the full path of the category hierarchy
     * 
     * @return A string representing the path from root to this category
     */
    @Transient
    public String getFullPath() {
        if (isRootCategory()) {
            return getName();
        }
        
        StringBuilder path = new StringBuilder();
        Category current = this;
        
        while (current != null) {
            path.insert(0, current.getName());
            current = current.getParentCategory();
            
            if (current != null) {
                path.insert(0, " > ");
            }
        }
        
        return path.toString();
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", level=" + level +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Category category = (Category) o;
        return getId() != null && getId().equals(category.getId());
    }

    @Override
    public int hashCode() {
        // Use ID for hashCode calculation if available, otherwise use the default implementation
        return getId() != null ? getId().hashCode() : super.hashCode();
    }
}