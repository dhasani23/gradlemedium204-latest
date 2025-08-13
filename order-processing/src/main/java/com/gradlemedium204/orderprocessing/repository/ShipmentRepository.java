package com.gradlemedium204.orderprocessing.repository;

import com.gradlemedium204.orderprocessing.entity.Shipment;
import com.gradlemedium204.orderprocessing.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for shipment data access operations and tracking queries.
 * 
 * This interface provides methods to query shipment data from the database, including 
 * finding shipments by order ID, tracking number, status, and carrier. It extends
 * JpaRepository to leverage Spring Data JPA's built-in CRUD operations and pagination support.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    
    /**
     * Finds shipment for a specific order.
     * 
     * @param orderId the ID of the order
     * @return an Optional containing the shipment if found, or empty if not found
     */
    Optional<Shipment> findByOrderId(Long orderId);
    
    /**
     * Finds shipment by tracking number.
     * Tracking numbers are unique identifiers provided by shipping carriers.
     * 
     * @param trackingNumber the tracking number to search for
     * @return an Optional containing the shipment if found, or empty if not found
     */
    Optional<Shipment> findByTrackingNumber(String trackingNumber);
    
    /**
     * Finds shipments by status.
     * This method is useful for finding all shipments in a particular state,
     * such as all shipments that are currently in transit or pending.
     * 
     * @param status the shipment status to filter by
     * @return a List of shipments with the specified status
     */
    List<Shipment> findByStatus(ShipmentStatus status);
    
    /**
     * Finds shipments by carrier.
     * This method allows filtering shipments by the shipping carrier
     * (e.g., USPS, FedEx, UPS).
     * 
     * @param carrier the shipping carrier name
     * @return a List of shipments with the specified carrier
     */
    List<Shipment> findByCarrier(String carrier);
    
    // TODO: Add query method for finding shipments by estimated delivery date range
    
    // TODO: Add query method for finding delayed shipments (where current date > estimated delivery date 
    // and status is not DELIVERED)
}