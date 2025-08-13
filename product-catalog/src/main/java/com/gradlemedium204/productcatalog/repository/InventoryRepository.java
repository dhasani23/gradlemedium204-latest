package com.gradlemedium204.productcatalog.repository;

import com.gradlemedium204.productcatalog.model.Inventory;
import com.gradlemedium204.productcatalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for inventory data access operations.
 * Provides methods to query and manipulate inventory data in the database.
 * 
 * This repository extends JpaRepository to inherit basic CRUD operations and
 * defines custom query methods for specific inventory management needs.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    /**
     * Find inventory record for a specific product.
     *
     * @param product the product to find inventory for
     * @return an Optional containing the inventory if found, empty otherwise
     */
    Optional<Inventory> findByProduct(Product product);
    
    /**
     * Find all inventory records where quantity is less than the reorder level.
     * This query is useful for identifying products that need to be restocked.
     *
     * @return list of inventory records with low stock
     */
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.reorderLevel")
    List<Inventory> findByQuantityLessThanReorderLevel();
    
    /**
     * Find all inventory records in a specific warehouse location.
     * This is useful for warehouse-specific inventory management.
     *
     * @param warehouseLocation the warehouse location code/identifier to search for
     * @return list of inventory records in the specified warehouse
     */
    List<Inventory> findByWarehouseLocation(String warehouseLocation);
    
    /**
     * Find all inventory records with quantity greater than the specified value.
     * This is useful for identifying well-stocked items or potential overstock.
     *
     * @param quantity the quantity threshold
     * @return list of inventory records with quantity exceeding the specified value
     */
    List<Inventory> findByQuantityGreaterThan(Integer quantity);
    
    /**
     * Find inventory records where available quantity (total - reserved) is less than specified value.
     * This helps identify products that may appear well-stocked but have limited available inventory
     * due to reservations.
     * 
     * @param availableQuantity the available quantity threshold
     * @return list of inventory records with limited available inventory
     */
    @Query("SELECT i FROM Inventory i WHERE (i.quantity - i.reservedQuantity) < :availableQuantity")
    List<Inventory> findByAvailableQuantityLessThan(Integer availableQuantity);
    
    /**
     * Find inventory records for products in a specific category.
     * Useful for category-based inventory analysis.
     *
     * @param categoryId the category ID to filter by
     * @return list of inventory records for products in the specified category
     */
    @Query("SELECT i FROM Inventory i WHERE i.product.category.id = :categoryId")
    List<Inventory> findByProductCategoryId(Long categoryId);
    
    /**
     * Find inventory records with their reserved quantity exceeding a specified threshold.
     * This helps identify products with high pending order volume.
     * 
     * @param threshold the reservation threshold
     * @return list of inventory records with high reservation levels
     */
    List<Inventory> findByReservedQuantityGreaterThan(Integer threshold);
    
    // TODO: Add method to find inventory records that need replenishment with custom calculation
    // based on historical sales velocity and lead time
    
    // FIXME: Optimize query performance for large inventory datasets by adding appropriate indexes
}