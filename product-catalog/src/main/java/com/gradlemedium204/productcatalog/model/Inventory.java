package com.gradlemedium204.productcatalog.model;

import com.gradlemedium204.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Inventory entity tracking stock levels and warehouse information.
 * This class extends BaseEntity to inherit common fields like id, createdAt, and updatedAt.
 */
@Entity
@Table(name = "inventories")
public class Inventory extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Column(name = "reorder_level", nullable = false)
    private Integer reorderLevel;

    @Column(name = "max_stock_level")
    private Integer maxStockLevel;

    @Column(name = "warehouse_location", length = 50)
    private String warehouseLocation;

    @Column(name = "last_restock_date")
    private LocalDateTime lastRestockDate;

    /**
     * Default constructor required by JPA
     */
    public Inventory() {
        this.quantity = 0;
        this.reservedQuantity = 0;
        this.reorderLevel = 0;
    }

    /**
     * Constructor with required fields
     *
     * @param product       Product associated with this inventory
     * @param quantity      Initial quantity
     * @param reorderLevel  Minimum stock level before reordering
     */
    public Inventory(Product product, Integer quantity, Integer reorderLevel) {
        this.product = product;
        this.quantity = quantity;
        this.reservedQuantity = 0;
        this.reorderLevel = reorderLevel;
    }

    /**
     * Get inventory ID
     *
     * @return the inventory ID
     */
    public Long getId() {
        return super.getId();
    }

    /**
     * Set inventory ID
     *
     * @param id the inventory ID to set
     */
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Get associated product
     *
     * @return the product
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Set associated product
     *
     * @param product the product to set
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get total quantity
     *
     * @return the quantity
     */
    public Integer getQuantity() {
        return quantity;
    }

    /**
     * Set total quantity
     *
     * @param quantity the quantity to set
     */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /**
     * Get reserved quantity for pending orders
     *
     * @return the reserved quantity
     */
    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    /**
     * Set reserved quantity for pending orders
     *
     * @param reservedQuantity the reserved quantity to set
     */
    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    /**
     * Get available quantity (total - reserved)
     *
     * @return the available quantity
     */
    public Integer getAvailableQuantity() {
        return quantity - reservedQuantity;
    }

    /**
     * Get minimum stock level before reorder
     *
     * @return the reorder level
     */
    public Integer getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Set minimum stock level before reorder
     *
     * @param reorderLevel the reorder level to set
     */
    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Get maximum stock level
     *
     * @return the max stock level
     */
    public Integer getMaxStockLevel() {
        return maxStockLevel;
    }

    /**
     * Set maximum stock level
     *
     * @param maxStockLevel the max stock level to set
     */
    public void setMaxStockLevel(Integer maxStockLevel) {
        this.maxStockLevel = maxStockLevel;
    }

    /**
     * Get warehouse location identifier
     *
     * @return the warehouse location
     */
    public String getWarehouseLocation() {
        return warehouseLocation;
    }

    /**
     * Set warehouse location identifier
     *
     * @param warehouseLocation the warehouse location to set
     */
    public void setWarehouseLocation(String warehouseLocation) {
        this.warehouseLocation = warehouseLocation;
    }

    /**
     * Get last restock date
     *
     * @return the last restock date
     */
    public LocalDateTime getLastRestockDate() {
        return lastRestockDate;
    }

    /**
     * Set last restock date
     *
     * @param lastRestockDate the last restock date to set
     */
    public void setLastRestockDate(LocalDateTime lastRestockDate) {
        this.lastRestockDate = lastRestockDate;
    }

    /**
     * Reserve stock for an order.
     * Returns true if reservation was successful, false if insufficient stock.
     *
     * @param quantity the quantity to reserve
     * @return true if reservation successful, false otherwise
     */
    public boolean reserveStock(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to reserve must be positive");
        }
        
        if (getAvailableQuantity() >= quantity) {
            this.reservedQuantity += quantity;
            return true;
        }
        
        // FIXME: Consider implementing partial reservation logic for backorder scenarios
        return false;
    }

    /**
     * Release previously reserved stock.
     *
     * @param quantity the quantity to release
     */
    public void releaseReservedStock(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to release must be positive");
        }
        
        if (quantity > this.reservedQuantity) {
            // TODO: Implement proper logging for inconsistent inventory state
            this.reservedQuantity = 0;
        } else {
            this.reservedQuantity -= quantity;
        }
    }

    /**
     * Check if stock is below reorder level.
     *
     * @return true if stock is below reorder level, false otherwise
     */
    public boolean isLowStock() {
        return this.quantity <= this.reorderLevel;
    }
    
    /**
     * Adds stock to the inventory and updates the last restock date.
     * 
     * @param additionalQuantity the quantity to add
     * @return the new total quantity
     */
    public Integer addStock(Integer additionalQuantity) {
        if (additionalQuantity == null || additionalQuantity <= 0) {
            throw new IllegalArgumentException("Quantity to add must be positive");
        }
        
        this.quantity += additionalQuantity;
        this.lastRestockDate = LocalDateTime.now();
        
        // TODO: Implement notification logic when stock exceeds maxStockLevel
        return this.quantity;
    }
    
    /**
     * Removes stock from inventory.
     * 
     * @param quantityToRemove the quantity to remove
     * @return the new total quantity
     * @throws IllegalStateException if there is insufficient available stock
     */
    public Integer removeStock(Integer quantityToRemove) {
        if (quantityToRemove == null || quantityToRemove <= 0) {
            throw new IllegalArgumentException("Quantity to remove must be positive");
        }
        
        if (getAvailableQuantity() < quantityToRemove) {
            throw new IllegalStateException("Insufficient available stock");
        }
        
        this.quantity -= quantityToRemove;
        return this.quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        Inventory inventory = (Inventory) o;
        return Objects.equals(product, inventory.product) &&
                Objects.equals(warehouseLocation, inventory.warehouseLocation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), product, warehouseLocation);
    }

    @Override
    public String toString() {
        return "Inventory{" +
                "id=" + getId() +
                ", product=" + (product != null ? product.getSku() : "null") +
                ", quantity=" + quantity +
                ", reservedQuantity=" + reservedQuantity +
                ", warehouseLocation='" + warehouseLocation + '\'' +
                '}';
    }
}