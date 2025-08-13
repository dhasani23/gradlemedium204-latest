package com.gradlemedium204.productcatalog.validator;

import com.gradlemedium204.productcatalog.dto.InventoryDto;
import com.gradlemedium204.common.exception.ValidationException;
import com.gradlemedium204.common.dto.ValidationError;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validator class for inventory data validation.
 * 
 * This class provides validation methods for inventory-related data to ensure data 
 * integrity and business rule compliance before persistence or business operations.
 */
public class InventoryValidator {

    // Constants for validation rules
    private static final int MIN_QUANTITY = 0;
    private static final int MAX_QUANTITY = 1000000; // 1 million units max
    private static final int MIN_REORDER_LEVEL = 1;
    private static final int MAX_REORDER_LEVEL = 100000;
    private static final int MAX_WAREHOUSE_LOCATION_LENGTH = 50;
    private static final Pattern WAREHOUSE_LOCATION_PATTERN = Pattern.compile("^[A-Z][0-9]{2}-[A-Z][0-9]{2}-[0-9]{3}$");

    /**
     * Validates all inventory data in the provided InventoryDto.
     * 
     * @param inventoryDto The inventory data to validate
     * @throws ValidationException if any validation fails
     */
    public void validateInventory(InventoryDto inventoryDto) throws ValidationException {
        if (inventoryDto == null) {
            throw new ValidationException("Inventory data cannot be null");
        }

        List<ValidationError> errors = new ArrayList<>();

        // Validate required fields
        if (inventoryDto.getProductId() == null) {
            errors.add(ValidationError.of("productId", null, "Product ID is required"));
        }

        // Validate quantity
        try {
            validateQuantity(inventoryDto.getQuantity());
        } catch (ValidationException e) {
            errors.addAll(e.getValidationErrors());
        }

        // Validate reorder level
        try {
            validateReorderLevel(inventoryDto.getReorderLevel());
        } catch (ValidationException e) {
            errors.addAll(e.getValidationErrors());
        }

        // Validate warehouse location
        try {
            validateWarehouseLocation(inventoryDto.getWarehouseLocation());
        } catch (ValidationException e) {
            errors.addAll(e.getValidationErrors());
        }

        // Check if max stock level is greater than reorder level
        if (inventoryDto.getMaxStockLevel() != null && inventoryDto.getReorderLevel() != null) {
            if (inventoryDto.getMaxStockLevel() <= inventoryDto.getReorderLevel()) {
                errors.add(ValidationError.of(
                    "maxStockLevel", 
                    inventoryDto.getMaxStockLevel(), 
                    "Maximum stock level must be greater than reorder level"
                ));
            }
        }

        // Throw exception if any errors were found
        if (!errors.isEmpty()) {
            throw new ValidationException("Inventory validation failed", errors);
        }
    }

    /**
     * Validates the inventory quantity.
     * 
     * @param quantity The quantity to validate
     * @throws ValidationException if the quantity is invalid
     */
    public void validateQuantity(Integer quantity) throws ValidationException {
        if (quantity == null) {
            throw ValidationException.forField(
                "Invalid quantity", 
                "quantity", 
                null, 
                "Quantity cannot be null"
            );
        }

        if (quantity < MIN_QUANTITY) {
            throw ValidationException.forField(
                "Invalid quantity", 
                "quantity", 
                quantity, 
                "Quantity cannot be negative"
            );
        }

        if (quantity > MAX_QUANTITY) {
            throw ValidationException.forField(
                "Invalid quantity", 
                "quantity", 
                quantity, 
                "Quantity exceeds maximum allowed value of " + MAX_QUANTITY
            );
        }
    }

    /**
     * Validates the reorder level.
     * 
     * @param reorderLevel The reorder level to validate
     * @throws ValidationException if the reorder level is invalid
     */
    public void validateReorderLevel(Integer reorderLevel) throws ValidationException {
        if (reorderLevel == null) {
            throw ValidationException.forField(
                "Invalid reorder level", 
                "reorderLevel", 
                null, 
                "Reorder level cannot be null"
            );
        }

        if (reorderLevel < MIN_REORDER_LEVEL) {
            throw ValidationException.forField(
                "Invalid reorder level", 
                "reorderLevel", 
                reorderLevel, 
                "Reorder level must be at least " + MIN_REORDER_LEVEL
            );
        }

        if (reorderLevel > MAX_REORDER_LEVEL) {
            throw ValidationException.forField(
                "Invalid reorder level", 
                "reorderLevel", 
                reorderLevel, 
                "Reorder level exceeds maximum allowed value of " + MAX_REORDER_LEVEL
            );
        }
    }

    /**
     * Validates the warehouse location.
     * 
     * @param warehouseLocation The warehouse location to validate
     * @throws ValidationException if the warehouse location is invalid
     */
    public void validateWarehouseLocation(String warehouseLocation) throws ValidationException {
        if (warehouseLocation == null || warehouseLocation.trim().isEmpty()) {
            throw ValidationException.forField(
                "Invalid warehouse location", 
                "warehouseLocation", 
                warehouseLocation, 
                "Warehouse location is required"
            );
        }

        if (warehouseLocation.length() > MAX_WAREHOUSE_LOCATION_LENGTH) {
            throw ValidationException.forField(
                "Invalid warehouse location", 
                "warehouseLocation", 
                warehouseLocation, 
                "Warehouse location exceeds maximum length of " + MAX_WAREHOUSE_LOCATION_LENGTH + " characters"
            );
        }

        // Check format - expecting format like "A01-B02-123"
        if (!WAREHOUSE_LOCATION_PATTERN.matcher(warehouseLocation).matches()) {
            throw ValidationException.forField(
                "Invalid warehouse location", 
                "warehouseLocation", 
                warehouseLocation, 
                "Warehouse location must be in format 'A01-B02-123'"
            );
        }
    }

    /**
     * Validates if the requested quantity can be reserved from available stock.
     * 
     * @param availableQuantity The available quantity in inventory
     * @param requestedQuantity The quantity being requested
     * @throws ValidationException if the reservation is invalid
     */
    public void validateStockReservation(Integer availableQuantity, Integer requestedQuantity) throws ValidationException {
        if (availableQuantity == null) {
            throw ValidationException.forField(
                "Invalid stock reservation", 
                "availableQuantity", 
                null, 
                "Available quantity cannot be null"
            );
        }

        if (requestedQuantity == null) {
            throw ValidationException.forField(
                "Invalid stock reservation", 
                "requestedQuantity", 
                null, 
                "Requested quantity cannot be null"
            );
        }

        if (requestedQuantity <= 0) {
            throw ValidationException.forField(
                "Invalid stock reservation", 
                "requestedQuantity", 
                requestedQuantity, 
                "Requested quantity must be greater than zero"
            );
        }

        // Check if enough stock is available
        if (requestedQuantity > availableQuantity) {
            throw ValidationException.forField(
                "Insufficient stock", 
                "requestedQuantity", 
                requestedQuantity, 
                "Requested quantity exceeds available stock (" + availableQuantity + ")"
            );
        }
    }
}