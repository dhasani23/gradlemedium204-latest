package com.gradlemedium204.productcatalog.dto;

import com.gradlemedium204.common.dto.BaseDto;
import java.time.LocalDateTime;

/**
 * Data transfer object for inventory information.
 * This DTO provides a data container for transferring inventory data between layers
 * and across system boundaries.
 */
public class InventoryDto extends BaseDto {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Product identifier that this inventory record is associated with
     */
    private Long productId;
    
    /**
     * Total available quantity in inventory
     */
    private Integer quantity;
    
    /**
     * Quantity that is reserved for pending orders
     */
    private Integer reservedQuantity;
    
    /**
     * The level at which reordering should be triggered
     */
    private Integer reorderLevel;
    
    /**
     * Maximum allowed stock level
     */
    private Integer maxStockLevel;
    
    /**
     * Physical location in warehouse where the product is stored
     */
    private String warehouseLocation;
    
    /**
     * Date and time when the inventory was last restocked
     */
    private LocalDateTime lastRestockDate;

    /**
     * Product SKU - a transient field populated by the service layer
     */
    private String productSku;
    
    /**
     * Product name - a transient field populated by the service layer
     */
    private String productName;
    
    /**
     * Default constructor
     */
    public InventoryDto() {
        // Default constructor
    }

    /**
     * Constructor with ID
     * 
     * @param id Inventory identifier
     */
    public InventoryDto(Long id) {
        super(id);
    }

    /**
     * Get inventory ID
     * 
     * @return The inventory identifier
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Set inventory ID
     * 
     * @param id The inventory identifier
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Get product ID
     * 
     * @return The product identifier
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Set product ID
     * 
     * @param productId The product identifier
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get total quantity
     * 
     * @return The total quantity in inventory
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Set total quantity
     * 
     * @param quantity The total quantity in inventory
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Get reserved quantity
     * 
     * @return The quantity reserved for orders
     */
    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    /**
     * Set reserved quantity
     * 
     * @param reservedQuantity The quantity reserved for orders
     */
    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    /**
     * Get reorder level
     * 
     * @return The level at which reordering should be triggered
     */
    public Integer getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Set reorder level
     * 
     * @param reorderLevel The level at which reordering should be triggered
     */
    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Get maximum stock level
     * 
     * @return The maximum allowed stock level
     */
    public Integer getMaxStockLevel() {
        return maxStockLevel;
    }

    /**
     * Set maximum stock level
     * 
     * @param maxStockLevel The maximum allowed stock level
     */
    public void setMaxStockLevel(Integer maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }

    /**
     * Get warehouse location
     * 
     * @return The warehouse location
     */
    public String getWarehouseLocation() {
        return warehouseLocation;
    }

    /**
     * Set warehouse location
     * 
     * @param warehouseLocation The warehouse location
     */
    public void setWarehouseLocation(String warehouseLocation) {
        this.warehouseLocation = warehouseLocation;
    }

    /**
     * Get last restock date
     * 
     * @return The date when inventory was last restocked
     */
    public LocalDateTime getLastRestockDate() {
        return lastRestockDate;
    }

    /**
     * Set last restock date
     * 
     * @param lastRestockDate The date when inventory was last restocked
     */
    public void setLastRestockDate(LocalDateTime lastRestockDate) {
        this.lastRestockDate = lastRestockDate;
    }

    /**
     * Get product SKU
     * 
     * @return The product SKU
     */
    public String getProductSku() {
        return productSku;
    }

    /**
     * Set product SKU
     * 
     * @param productSku The product SKU to set
     */
    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    /**
     * Get product name
     * 
     * @return The product name
     */
    public String getProductName() {
        return productName;
    }

    /**
     * Set product name
     * 
     * @param productName The product name to set
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * Calculate and return the currently available quantity
     * (total quantity minus reserved quantity)
     * 
     * @return The available quantity
     */
    public Integer getAvailableQuantity() {
        if (quantity == null || reservedQuantity == null) {
            return 0;
        }
        return Math.max(0, quantity - reservedQuantity);
    }

    /**
     * Check if the current stock level is below the reorder level
     * 
     * @return true if available quantity is below reorder level, false otherwise
     */
    public boolean isLowStock() {
        Integer availableQty = getAvailableQuantity();
        return reorderLevel != null && availableQty <= reorderLevel;
    }

    @Override
    public String toString() {
        return "InventoryDto{" +
               "id=" + getId() +
               ", productId=" + productId +
               ", productSku='" + productSku + '\'' +
               ", productName='" + productName + '\'' +
               ", quantity=" + quantity +
               ", reservedQuantity=" + reservedQuantity +
               ", availableQuantity=" + getAvailableQuantity() +
               ", reorderLevel=" + reorderLevel +
               ", maxStockLevel=" + maxStockLevel +
               ", warehouseLocation='" + warehouseLocation + '\'' +
               ", lastRestockDate=" + lastRestockDate +
               '}';
    }
}