package com.gradlemedium204.productcatalog.service;

import com.gradlemedium204.awsintegration.service.SnsService;
import com.gradlemedium204.productcatalog.dto.InventoryDto;
import com.gradlemedium204.productcatalog.mapper.InventoryMapper;
import com.gradlemedium204.productcatalog.mapper.InventoryMapperAdapter;
import com.gradlemedium204.productcatalog.model.Inventory;
import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.repository.InventoryRepository;
import com.gradlemedium204.productcatalog.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for inventory management and stock tracking.
 * This service handles inventory business logic including updates, reservations,
 * stock level checks, and low stock alerts.
 */
@Service
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);
    
    @Value("${aws.sns.inventory-alerts-topic:inventory-alerts}")
    private String inventoryAlertsTopic;
    
    @Value("${inventory.low-stock-threshold-percentage:10}")
    private int lowStockThresholdPercentage;
    
    private final InventoryRepository inventoryRepository;
    private final InventoryMapperAdapter inventoryMapperAdapter;
    private final SnsService snsService;
    private final ProductRepository productRepository;
    
    /**
     * Constructor for InventoryService with all required dependencies
     *
     * @param inventoryRepository Repository for inventory data access
     * @param inventoryMapperAdapter Adapter for inventory entity to DTO conversion
     * @param snsService SNS service for inventory notifications
     * @param productRepository Repository for product data access
     */
    @Autowired
    public InventoryService(
            InventoryRepository inventoryRepository, 
            InventoryMapperAdapter inventoryMapperAdapter, 
            SnsService snsService,
            ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryMapperAdapter = inventoryMapperAdapter;
        this.snsService = snsService;
        this.productRepository = productRepository;
    }
    
    /**
     * Update inventory levels for a product
     *
     * @param productId ID of the product to update inventory for
     * @param inventoryDto DTO containing updated inventory information
     * @return Updated inventory DTO
     * @throws IllegalArgumentException if product not found or inventory data invalid
     */
    @Transactional
    public InventoryDto updateInventory(Long productId, InventoryDto inventoryDto) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (inventoryDto == null) {
            throw new IllegalArgumentException("Inventory data cannot be null");
        }
        
        // Find product
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        // Find existing inventory or create new one
        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElse(new Inventory());
        
        // If new inventory, set product
        if (inventory.getId() == null) {
            inventory.setProduct(product);
        }
        
        // Update inventory fields from DTO
        if (inventoryDto.getQuantity() != null) {
            inventory.setQuantity(inventoryDto.getQuantity());
        }
        if (inventoryDto.getReservedQuantity() != null) {
            inventory.setReservedQuantity(inventoryDto.getReservedQuantity());
        }
        if (inventoryDto.getReorderLevel() != null) {
            inventory.setReorderLevel(inventoryDto.getReorderLevel());
        }
        if (inventoryDto.getMaxStockLevel() != null) {
            inventory.setMaxStockLevel(inventoryDto.getMaxStockLevel());
        }
        if (inventoryDto.getWarehouseLocation() != null) {
            inventory.setWarehouseLocation(inventoryDto.getWarehouseLocation());
        }
        
        // Set last restock date if quantity increased
        if (inventory.getId() != null && inventoryDto.getQuantity() > inventory.getQuantity()) {
            inventory.setLastRestockDate(LocalDateTime.now());
        }
        
        // Save inventory
        Inventory savedInventory = inventoryRepository.save(inventory);
        
        // Check if stock is low after update
        if (savedInventory.isLowStock()) {
            InventoryDto savedDto = inventoryMapperAdapter.convertToDto(savedInventory);
            try {
                sendLowStockAlert(savedDto);
            } catch (Exception e) {
                // Log but don't fail the transaction
                logger.error("Failed to send low stock alert for product ID: {}", productId, e);
            }
        }
        
        return inventoryMapperAdapter.convertToDto(savedInventory);
    }
    
    /**
     * Get inventory information for a specific product
     *
     * @param productId ID of the product
     * @return Inventory DTO for the product
     * @throws IllegalArgumentException if product not found
     */
    public InventoryDto getInventoryByProduct(Long productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElse(null);
        
        // If no inventory record exists, return a default DTO
        if (inventory == null) {
            InventoryDto dto = new InventoryDto();
            dto.setProductId(productId);
            dto.setQuantity(0);
            dto.setReservedQuantity(0);
            dto.setReorderLevel(0);
            return dto;
        }
        
        return inventoryMapperAdapter.convertToDto(inventory);
    }
    
    /**
     * Reserve stock for an order
     * This reduces available inventory without changing the total quantity
     *
     * @param productId ID of the product
     * @param quantity Quantity to reserve
     * @return true if reservation was successful, false if insufficient stock
     * @throws IllegalArgumentException if product not found or quantity invalid
     */
    @Transactional
    public boolean reserveStock(Long productId, Integer quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive number");
        }
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for product ID: " + productId));
        
        // Try to reserve stock
        boolean reserved = inventory.reserveStock(quantity);
        
        if (reserved) {
            inventoryRepository.save(inventory);
            logger.info("Reserved {} units for product ID: {}", quantity, productId);
            
            // Check if available stock is now low after reservation
            if (inventory.getAvailableQuantity() <= inventory.getReorderLevel()) {
                try {
                    sendLowStockAlert(inventoryMapperAdapter.convertToDto(inventory));
                } catch (Exception e) {
                    // Log but don't fail the transaction
                    logger.error("Failed to send low stock alert after reservation for product ID: {}", productId, e);
                }
            }
        } else {
            logger.warn("Insufficient stock to reserve {} units for product ID: {}", quantity, productId);
        }
        
        return reserved;
    }
    
    /**
     * Release previously reserved stock
     * This makes reserved inventory available again
     *
     * @param productId ID of the product
     * @param quantity Quantity to release
     * @throws IllegalArgumentException if product not found or quantity invalid
     */
    @Transactional
    public void releaseStock(Long productId, Integer quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive number");
        }
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() -> new IllegalArgumentException("Inventory not found for product ID: " + productId));
        
        // Release the stock
        inventory.releaseReservedStock(quantity);
        
        inventoryRepository.save(inventory);
        logger.info("Released {} units of reserved stock for product ID: {}", quantity, productId);
    }
    
    /**
     * Get products with low stock levels
     * Low stock is defined as inventory at or below reorder level
     *
     * @return List of inventory DTOs with low stock
     */
    public List<InventoryDto> getLowStockItems() {
        List<Inventory> lowStockItems = inventoryRepository.findByQuantityLessThanReorderLevel();
        return lowStockItems.stream()
                .map(inventoryMapperAdapter::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Send low stock alert notification via SNS
     *
     * @param inventoryDto Inventory DTO with low stock
     */
    public void sendLowStockAlert(InventoryDto inventoryDto) {
        if (inventoryDto == null) {
            throw new IllegalArgumentException("Inventory DTO cannot be null");
        }
        
        try {
            // Create alert message
            String subject = "Low Stock Alert: " + 
                    (inventoryDto.getProductSku() != null ? inventoryDto.getProductSku() : "Product ID " + inventoryDto.getProductId());
            
            String message = String.format(
                    "Low stock alert for product: %s\n" +
                    "Current quantity: %d\n" +
                    "Reserved quantity: %d\n" +
                    "Available quantity: %d\n" +
                    "Reorder level: %d\n" +
                    "Warehouse location: %s\n" +
                    "Alert time: %s",
                    inventoryDto.getProductName() != null ? inventoryDto.getProductName() : "Product ID " + inventoryDto.getProductId(),
                    inventoryDto.getQuantity(),
                    inventoryDto.getReservedQuantity(),
                    inventoryDto.getAvailableQuantity(),
                    inventoryDto.getReorderLevel(),
                    inventoryDto.getWarehouseLocation() != null ? inventoryDto.getWarehouseLocation() : "Not specified",
                    LocalDateTime.now()
            );
            
            // Publish to SNS topic
            snsService.publishWithSubject(inventoryAlertsTopic, subject, message);
            logger.info("Sent low stock alert for product ID: {}", inventoryDto.getProductId());
        } catch (Exception e) {
            logger.error("Failed to send low stock alert via SNS for product ID: {}", 
                    inventoryDto.getProductId(), e);
            // FIXME: Implement retry mechanism for failed notifications
            throw new RuntimeException("Failed to send low stock alert", e);
        }
    }
    
    /**
     * Check inventory levels across all products and send alerts for low stock items
     * This method can be scheduled to run periodically
     *
     * @return Number of low stock alerts sent
     */
    @Transactional(readOnly = true)
    public int checkAndAlertLowStockItems() {
        List<InventoryDto> lowStockItems = getLowStockItems();
        int alertCount = 0;
        
        for (InventoryDto item : lowStockItems) {
            try {
                sendLowStockAlert(item);
                alertCount++;
            } catch (Exception e) {
                // Log but continue processing other items
                logger.error("Failed to send low stock alert for product ID: {}", item.getProductId(), e);
            }
        }
        
        logger.info("Sent {} low stock alerts", alertCount);
        return alertCount;
    }
    
    /**
     * Add stock to inventory
     *
     * @param productId ID of the product
     * @param quantity Quantity to add
     * @return Updated inventory DTO
     */
    @Transactional
    public InventoryDto addStock(Long productId, Integer quantity) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive number");
        }
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        
        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElse(new Inventory(product, 0, 0));
        
        inventory.addStock(quantity);
        inventory.setLastRestockDate(LocalDateTime.now());
        
        Inventory savedInventory = inventoryRepository.save(inventory);
        logger.info("Added {} units to inventory for product ID: {}", quantity, productId);
        
        return inventoryMapperAdapter.convertToDto(savedInventory);
    }
    
    /**
     * Check if a product has sufficient available stock
     *
     * @param productId ID of the product
     * @param quantity Quantity needed
     * @return true if sufficient stock is available, false otherwise
     */
    public boolean hasAvailableStock(Long productId, Integer quantity) {
        if (productId == null || quantity == null || quantity <= 0) {
            return false;
        }
        
        try {
            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                return false;
            }
            
            Inventory inventory = inventoryRepository.findByProduct(product).orElse(null);
            if (inventory == null) {
                return false;
            }
            
            return inventory.getAvailableQuantity() >= quantity;
        } catch (Exception e) {
            logger.error("Error checking available stock for product ID: {}", productId, e);
            return false;
        }
    }
    
    /**
     * Get products that need reordering soon based on current stock levels and a safety margin
     * 
     * @param safetyMarginPercent Percentage above reorder level to include in results
     * @return List of inventory DTOs that may need reordering soon
     */
    public List<InventoryDto> getItemsNeedingReorder(int safetyMarginPercent) {
        if (safetyMarginPercent < 0) {
            throw new IllegalArgumentException("Safety margin percentage must be non-negative");
        }
        
        List<Inventory> allInventory = inventoryRepository.findAll();
        List<InventoryDto> needReorder = new ArrayList<>();
        
        for (Inventory inv : allInventory) {
            // Calculate threshold with safety margin
            int threshold = (int) Math.ceil(inv.getReorderLevel() * (1 + safetyMarginPercent / 100.0));
            
            if (inv.getQuantity() <= threshold) {
                needReorder.add(inventoryMapperAdapter.convertToDto(inv));
            }
        }
        
        return needReorder;
    }
    
    // TODO: Implement inventory analysis for demand forecasting
    // TODO: Add integration with order system for automatic inventory adjustments
}