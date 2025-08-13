package com.gradlemedium204.orderprocessing.entity;

import com.gradlemedium204.common.entity.BaseEntity;
import com.gradlemedium204.orderprocessing.enums.ShipmentStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Shipment entity tracking shipping details and delivery information for orders.
 * This entity represents the shipping information associated with an order, including
 * tracking details, carrier information, shipping method, delivery dates, and status.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Entity
@Table(name = "shipments")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipment extends BaseEntity {
    
    /**
     * Unique tracking number for the shipment provided by the carrier.
     * Used for tracking the package's journey from origin to destination.
     */
    @NotBlank
    @Column(name = "tracking_number", unique = true, nullable = false)
    private String trackingNumber;
    
    /**
     * Reference to the order this shipment is for.
     */
    @NotNull
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    /**
     * The shipping carrier handling the delivery (e.g., USPS, FedEx, UPS).
     */
    @NotBlank
    @Column(name = "carrier", nullable = false)
    private String carrier;
    
    /**
     * Shipping method selected for the order (e.g., Standard, Express, Overnight).
     */
    @NotBlank
    @Column(name = "shipping_method", nullable = false)
    private String shippingMethod;
    
    /**
     * Current shipment status tracking the delivery progress.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ShipmentStatus status;
    
    /**
     * Cost of shipping the order.
     */
    @NotNull
    @Column(name = "shipping_cost", precision = 10, scale = 2, nullable = false)
    private BigDecimal shippingCost;
    
    /**
     * Estimated delivery date provided by the carrier.
     */
    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;
    
    /**
     * Actual date when the package was delivered.
     * Will be null until delivery is confirmed.
     */
    @Column(name = "actual_delivery_date")
    private LocalDate actualDeliveryDate;
    
    /**
     * List of tracking events for this shipment.
     * This is a transient field and not stored in the database.
     */
    private transient List<String> trackingEvents = new ArrayList<>();
    
    /**
     * Gets the tracking number for this shipment.
     * 
     * @return the tracking number
     */
    public String getTrackingNumber() {
        return trackingNumber;
    }
    
    /**
     * Updates the shipment status to reflect the current state of delivery.
     * Also updates the actual delivery date when status changes to DELIVERED.
     * 
     * @param status the new shipment status
     */
    public void updateStatus(ShipmentStatus status) {
        this.status = status;
        
        // Set actual delivery date when status changes to DELIVERED
        if (status == ShipmentStatus.DELIVERED && this.actualDeliveryDate == null) {
            this.actualDeliveryDate = LocalDate.now();
        }
        
        // TODO: Add event notification for status changes to notify customers
        
        // FIXME: Implement validation for state transitions to prevent invalid status changes
        // (e.g., DELIVERED should not be able to transition back to IN_TRANSIT)
    }
    
    /**
     * Checks if the shipment has been delivered to the customer.
     * 
     * @return true if the shipment has been delivered, false otherwise
     */
    public boolean isDelivered() {
        return status == ShipmentStatus.DELIVERED;
    }
    
    /**
     * Gets the tracking events for this shipment.
     * 
     * @return the list of tracking events
     */
    public List<String> getTrackingEvents() {
        return trackingEvents;
    }
    
    /**
     * Adds a tracking event to this shipment.
     * 
     * @param event the tracking event to add
     */
    public void addTrackingEvent(String event) {
        if (trackingEvents == null) {
            trackingEvents = new ArrayList<>();
        }
        trackingEvents.add(event);
    }
}