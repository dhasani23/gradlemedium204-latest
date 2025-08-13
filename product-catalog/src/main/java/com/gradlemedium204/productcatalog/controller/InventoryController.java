package com.gradlemedium204.productcatalog.controller;

import com.gradlemedium204.common.dto.ResponseDto;
import com.gradlemedium204.productcatalog.dto.InventoryDto;
import com.gradlemedium204.productcatalog.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for inventory management operations.
 * Provides endpoints for updating inventory, checking stock levels,
 * and retrieving inventory information.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);
    
    private final InventoryService inventoryService;
    
    /**
     * Constructor for dependency injection
     *
     * @param inventoryService Service for inventory business logic
     */
    @Autowired
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    
    /**
     * Get inventory information for a product
     *
     * @param productId Product identifier
     * @return Inventory information for the product
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ResponseDto<InventoryDto>> getInventory(@PathVariable Long productId) {
        log.info("Fetching inventory for product with ID: {}", productId);
        
        InventoryDto inventoryDto = inventoryService.getInventoryByProduct(productId);
        
        ResponseDto<InventoryDto> response = new ResponseDto<>();
        response.setSuccess(true);
        response.setData(inventoryDto);
        response.setMessage("Inventory retrieved successfully");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Update inventory for a product
     *
     * @param productId Product identifier
     * @param inventoryDto Inventory information to update
     * @return Updated inventory information
     */
    @PutMapping("/{productId}")
    public ResponseEntity<ResponseDto<InventoryDto>> updateInventory(
            @PathVariable Long productId,
            @RequestBody InventoryDto inventoryDto) {
        log.info("Updating inventory for product with ID: {}", productId);
        
        // Ensure the productId in path matches the one in DTO
        inventoryDto.setProductId(productId);
        
        InventoryDto updatedInventory = inventoryService.updateInventory(productId, inventoryDto);
        
        ResponseDto<InventoryDto> response = new ResponseDto<>();
        response.setSuccess(true);
        response.setData(updatedInventory);
        response.setMessage("Inventory updated successfully");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Add stock to inventory
     *
     * @param productId Product identifier
     * @param quantity Quantity to add
     * @return Updated inventory information
     */
    @PostMapping("/{productId}/add-stock")
    public ResponseEntity<ResponseDto<InventoryDto>> addStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        log.info("Adding {} units to inventory for product with ID: {}", quantity, productId);
        
        InventoryDto updatedInventory = inventoryService.addStock(productId, quantity);
        
        ResponseDto<InventoryDto> response = new ResponseDto<>();
        response.setSuccess(true);
        response.setData(updatedInventory);
        response.setMessage(String.format("Added %d units to inventory", quantity));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get low stock items
     *
     * @return List of items with low stock
     */
    @GetMapping("/low-stock")
    public ResponseEntity<ResponseDto<List<InventoryDto>>> getLowStockItems() {
        log.info("Fetching low stock items");
        
        List<InventoryDto> lowStockItems = inventoryService.getLowStockItems();
        
        ResponseDto<List<InventoryDto>> response = new ResponseDto<>();
        response.setSuccess(true);
        response.setData(lowStockItems);
        response.setMessage(String.format("Found %d items with low stock", lowStockItems.size()));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get items needing reorder
     *
     * @param safetyMargin Safety margin percentage (default 10%)
     * @return List of items that need reordering
     */
    @GetMapping("/needs-reorder")
    public ResponseEntity<ResponseDto<List<InventoryDto>>> getItemsNeedingReorder(
            @RequestParam(defaultValue = "10") Integer safetyMargin) {
        log.info("Fetching items needing reorder with safety margin: {}%", safetyMargin);
        
        List<InventoryDto> needReorderItems = inventoryService.getItemsNeedingReorder(safetyMargin);
        
        ResponseDto<List<InventoryDto>> response = new ResponseDto<>();
        response.setSuccess(true);
        response.setData(needReorderItems);
        response.setMessage(String.format("Found %d items needing reorder", needReorderItems.size()));
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Check if product has available stock
     *
     * @param productId Product identifier
     * @param quantity Quantity to check
     * @return True if sufficient stock is available, false otherwise
     */
    @GetMapping("/{productId}/check-stock")
    public ResponseEntity<ResponseDto<Boolean>> checkAvailableStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {
        log.info("Checking if product with ID: {} has at least {} units available", productId, quantity);
        
        boolean hasStock = inventoryService.hasAvailableStock(productId, quantity);
        
        ResponseDto<Boolean> response = new ResponseDto<>();
        response.setSuccess(true);
        response.setData(hasStock);
        response.setMessage(hasStock 
                ? String.format("Product has sufficient stock (%d units requested)", quantity)
                : String.format("Product does not have sufficient stock (%d units requested)", quantity));
        
        return ResponseEntity.ok(response);
    }
}