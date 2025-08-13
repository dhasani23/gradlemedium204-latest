package com.gradlemedium204.productcatalog.controller;

import com.gradlemedium204.common.dto.ResponseDto;
import com.gradlemedium204.productcatalog.dto.CategoryDto;
import com.gradlemedium204.productcatalog.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for category management endpoints.
 * Provides CRUD operations for categories and hierarchical category management.
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Constructor for dependency injection.
     *
     * @param categoryService Service for category business operations
     */
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Endpoint to create a new category.
     *
     * @param categoryDto Data transfer object containing category information
     * @return ResponseEntity with the created category and HTTP status
     */
    @PostMapping
    public ResponseEntity<ResponseDto<CategoryDto>> createCategory(@RequestBody CategoryDto categoryDto) {
        try {
            CategoryDto createdCategory = categoryService.createCategory(categoryDto);
            ResponseDto<CategoryDto> response = ResponseDto.success(
                createdCategory,
                "Category created successfully",
                HttpStatus.CREATED.value()
            );
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        } catch (Exception e) {
            ResponseDto<CategoryDto> errorResponse = ResponseDto.error(
                "Failed to create category: " + e.getMessage(),
                "CATEGORY_CREATION_ERROR",
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Endpoint to update an existing category.
     *
     * @param id ID of the category to update
     * @param categoryDto Data transfer object containing updated category information
     * @return ResponseEntity with the updated category and HTTP status
     */
    @PutMapping("/{id}")
    public ResponseEntity<ResponseDto<CategoryDto>> updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryDto categoryDto) {
        try {
            CategoryDto updatedCategory = categoryService.updateCategory(id, categoryDto);
            ResponseDto<CategoryDto> response = ResponseDto.success(
                updatedCategory,
                "Category updated successfully",
                HttpStatus.OK.value()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            ResponseDto<CategoryDto> errorResponse = ResponseDto.error(
                "Failed to update category: " + e.getMessage(),
                "CATEGORY_UPDATE_ERROR",
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Endpoint to retrieve a category by its ID.
     *
     * @param id ID of the category to retrieve
     * @return ResponseEntity with the found category and HTTP status
     */
    @GetMapping("/{id}")
    public ResponseEntity<ResponseDto<CategoryDto>> getCategory(@PathVariable Long id) {
        try {
            CategoryDto category = categoryService.getCategoryById(id);
            ResponseDto<CategoryDto> response = ResponseDto.success(
                category,
                HttpStatus.OK.value()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            ResponseDto<CategoryDto> errorResponse = ResponseDto.error(
                "Failed to retrieve category: " + e.getMessage(),
                "CATEGORY_RETRIEVAL_ERROR",
                HttpStatus.NOT_FOUND.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Endpoint to retrieve all root categories (categories without a parent).
     *
     * @return ResponseEntity with list of root categories and HTTP status
     */
    @GetMapping("/roots")
    public ResponseEntity<ResponseDto<List<CategoryDto>>> getRootCategories() {
        try {
            List<CategoryDto> rootCategories = categoryService.getRootCategories();
            ResponseDto<List<CategoryDto>> response = ResponseDto.success(
                rootCategories,
                HttpStatus.OK.value()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            ResponseDto<List<CategoryDto>> errorResponse = ResponseDto.error(
                "Failed to retrieve root categories: " + e.getMessage(),
                "CATEGORY_RETRIEVAL_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Endpoint to retrieve all subcategories for a given parent category.
     *
     * @param parentId ID of the parent category
     * @return ResponseEntity with list of subcategories and HTTP status
     */
    @GetMapping("/parent/{parentId}/subcategories")
    public ResponseEntity<ResponseDto<List<CategoryDto>>> getSubCategories(@PathVariable Long parentId) {
        try {
            List<CategoryDto> subCategories = categoryService.getSubCategories(parentId);
            ResponseDto<List<CategoryDto>> response = ResponseDto.success(
                subCategories,
                HttpStatus.OK.value()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            ResponseDto<List<CategoryDto>> errorResponse = ResponseDto.error(
                "Failed to retrieve subcategories: " + e.getMessage(),
                "CATEGORY_RETRIEVAL_ERROR", 
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Endpoint to retrieve the full category hierarchy for a given category.
     * This includes the category itself, its ancestors, and optionally its descendants.
     *
     * @param categoryId ID of the category
     * @return ResponseEntity with list of categories in the hierarchy and HTTP status
     */
    @GetMapping("/{categoryId}/hierarchy")
    public ResponseEntity<ResponseDto<List<CategoryDto>>> getCategoryHierarchy(@PathVariable Long categoryId) {
        try {
            List<CategoryDto> hierarchy = categoryService.getCategoryHierarchy(categoryId);
            ResponseDto<List<CategoryDto>> response = ResponseDto.success(
                hierarchy,
                HttpStatus.OK.value()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            ResponseDto<List<CategoryDto>> errorResponse = ResponseDto.error(
                "Failed to retrieve category hierarchy: " + e.getMessage(),
                "CATEGORY_HIERARCHY_ERROR",
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Endpoint to delete a category by its ID.
     * This will fail if the category has subcategories or associated products.
     *
     * @param id ID of the category to delete
     * @return ResponseEntity with result message and HTTP status
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ResponseDto<Void>> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            ResponseDto<Void> response = ResponseDto.success(
                null,
                "Category deleted successfully",
                HttpStatus.OK.value()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            ResponseDto<Void> errorResponse = ResponseDto.error(
                "Failed to delete category: " + e.getMessage(),
                "CATEGORY_DELETION_ERROR",
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Endpoint to change the active status of a category.
     *
     * @param id ID of the category
     * @param isActive The active status to set
     * @return ResponseEntity with the updated category and HTTP status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ResponseDto<CategoryDto>> changeCategoryStatus(
            @PathVariable Long id,
            @RequestParam Boolean isActive) {
        try {
            CategoryDto updatedCategory = categoryService.changeCategoryActiveStatus(id, isActive);
            ResponseDto<CategoryDto> response = ResponseDto.success(
                updatedCategory,
                "Category status updated successfully",
                HttpStatus.OK.value()
            );
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            ResponseDto<CategoryDto> errorResponse = ResponseDto.error(
                "Failed to update category status: " + e.getMessage(),
                "CATEGORY_STATUS_UPDATE_ERROR",
                HttpStatus.BAD_REQUEST.value()
            );
            return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
        }
    }

    // FIXME: Add pagination support for large category lists
    // TODO: Add validation for category input data
    // TODO: Consider adding batch operations for category management
}