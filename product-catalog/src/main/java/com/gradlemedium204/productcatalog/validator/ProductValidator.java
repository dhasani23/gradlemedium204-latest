package com.gradlemedium204.productcatalog.validator;

import com.gradlemedium204.common.exception.ValidationException;
import com.gradlemedium204.productcatalog.dto.ProductDto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validator class for product data validation
 * 
 * Responsible for validating product information before it's processed by services.
 * Helps ensure data integrity and business rule compliance across the application.
 */
public class ProductValidator {
    
    // Regular expression for SKU format: 3 uppercase letters followed by 6 digits
    private static final Pattern SKU_PATTERN = Pattern.compile("^[A-Z]{3}\\d{6}$");
    
    // Minimum product name length
    private static final int MIN_NAME_LENGTH = 3;
    
    // Maximum product name length
    private static final int MAX_NAME_LENGTH = 100;
    
    // Minimum price value (inclusive)
    private static final BigDecimal MIN_PRICE = BigDecimal.ZERO;
    
    // Maximum price value (exclusive)
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000.00");
    
    /**
     * Validates all product data from a ProductDto
     * Performs comprehensive validation of all required product fields
     *
     * @param productDto the product data to validate
     * @throws ValidationException if any validation fails
     */
    public void validateProduct(ProductDto productDto) throws ValidationException {
        if (productDto == null) {
            throw new ValidationException("Product data cannot be null");
        }
        
        List<String> validationErrors = new ArrayList<>();
        
        try {
            validateProductName(productDto.getName());
        } catch (ValidationException e) {
            validationErrors.add("name: " + e.getMessage());
        }
        
        try {
            validateSku(productDto.getSku());
        } catch (ValidationException e) {
            validationErrors.add("sku: " + e.getMessage());
        }
        
        try {
            validatePrice(productDto.getCurrentPrice());
        } catch (ValidationException e) {
            validationErrors.add("price: " + e.getMessage());
        }
        
        try {
            validateCategory(productDto.getCategoryId());
        } catch (ValidationException e) {
            validationErrors.add("categoryId: " + e.getMessage());
        }
        
        // Additional validations for other fields could be added here
        
        if (!validationErrors.isEmpty()) {
            throw new ValidationException("Product validation failed with " + 
                    validationErrors.size() + " error(s): " + String.join("; ", validationErrors));
        }
    }
    
    /**
     * Validates a product name
     * Ensures the name meets length requirements and contains valid characters
     *
     * @param name the product name to validate
     * @throws ValidationException if validation fails
     */
    public void validateProductName(String name) throws ValidationException {
        if (name == null || name.trim().isEmpty()) {
            throw ValidationException.forField("Product name is required", 
                    "name", name, "Product name cannot be empty");
        }
        
        String trimmedName = name.trim();
        
        if (trimmedName.length() < MIN_NAME_LENGTH) {
            throw ValidationException.forField("Product name too short", 
                    "name", name, "Product name must be at least " + MIN_NAME_LENGTH + " characters");
        }
        
        if (trimmedName.length() > MAX_NAME_LENGTH) {
            throw ValidationException.forField("Product name too long", 
                    "name", name, "Product name cannot exceed " + MAX_NAME_LENGTH + " characters");
        }
        
        // Check for potentially problematic characters in name
        if (containsSpecialCharacters(trimmedName)) {
            // This is just a warning - we don't throw an exception
            // FIXME: Consider if we should block certain special characters in names
        }
    }
    
    /**
     * Validates a product SKU (Stock Keeping Unit)
     * Ensures SKU follows the specified format pattern
     *
     * @param sku the SKU to validate
     * @throws ValidationException if validation fails
     */
    public void validateSku(String sku) throws ValidationException {
        if (sku == null || sku.trim().isEmpty()) {
            throw ValidationException.forField("Product SKU is required", 
                    "sku", sku, "SKU cannot be empty");
        }
        
        if (!SKU_PATTERN.matcher(sku).matches()) {
            throw ValidationException.forField("Invalid SKU format", 
                    "sku", sku, "SKU must be in format: 3 uppercase letters followed by 6 digits (e.g., ABC123456)");
        }
        
        // TODO: Add validation to check if SKU already exists in the system
        // This would require a repository dependency and should be done at service level
    }
    
    /**
     * Validates a product price
     * Ensures the price is within acceptable range
     *
     * @param price the price to validate
     * @throws ValidationException if validation fails
     */
    public void validatePrice(BigDecimal price) throws ValidationException {
        if (price == null) {
            throw ValidationException.forField("Product price is required", 
                    "price", null, "Price cannot be null");
        }
        
        // Check minimum price (inclusive)
        if (price.compareTo(MIN_PRICE) < 0) {
            throw ValidationException.forField("Invalid product price", 
                    "price", price, "Price cannot be negative");
        }
        
        // Check maximum price (exclusive)
        if (price.compareTo(MAX_PRICE) >= 0) {
            throw ValidationException.forField("Invalid product price", 
                    "price", price, "Price cannot exceed " + MAX_PRICE);
        }
        
        // Check decimal places (scale)
        if (price.scale() > 2) {
            throw ValidationException.forField("Invalid price format", 
                    "price", price, "Price cannot have more than 2 decimal places");
        }
    }
    
    /**
     * Validates a product category ID
     * Ensures the category exists and is valid
     *
     * @param categoryId the category ID to validate
     * @throws ValidationException if validation fails
     */
    public void validateCategory(Long categoryId) throws ValidationException {
        if (categoryId == null) {
            throw ValidationException.forField("Product category is required", 
                    "categoryId", null, "Category ID cannot be null");
        }
        
        if (categoryId <= 0) {
            throw ValidationException.forField("Invalid category ID", 
                    "categoryId", categoryId, "Category ID must be a positive number");
        }
        
        // TODO: Add validation to check if category exists in the database
        // This would require a repository dependency and should be done at service level
    }
    
    /**
     * Checks if a string contains special characters that might need attention
     * 
     * @param text the string to check
     * @return true if special characters are found, false otherwise
     */
    private boolean containsSpecialCharacters(String text) {
        // Basic check for potentially problematic characters
        // This is a simplified version - real implementation might be more sophisticated
        return text != null && text.matches(".*[<>\\\\{}/].*");
    }
    
    // TODO: Add validation for product images (format, size, dimensions)
    
    // TODO: Add validation for product attributes (name/value pairs)
    
    // FIXME: Consider making validation rules configurable through properties
}