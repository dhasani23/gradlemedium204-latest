package com.gradlemedium204.orderprocessing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data transfer object for shipment information exchange.
 * This DTO is used to transfer shipment data between different layers of the application
 * and for API responses related to shipment tracking and management.
 *
 * @author gradlemedium204
 * @version 1.0
 */
public class ShipmentDto {

    private Long shipmentId;
    private String trackingNumber;
    private Long orderId;
    private String carrier;
    private String shippingMethod;
    private String status;
    private BigDecimal shippingCost;
    private LocalDate estimatedDeliveryDate;

    /**
     * Default constructor
     */
    public ShipmentDto() {
        // Default constructor
    }

    /**
     * Parameterized constructor to create a shipment DTO with all fields
     *
     * @param shipmentId           The shipment identifier
     * @param trackingNumber       The tracking number
     * @param orderId              The associated order ID
     * @param carrier              The shipping carrier
     * @param shippingMethod       The shipping method
     * @param status               The shipment status
     * @param shippingCost         The shipping cost
     * @param estimatedDeliveryDate The estimated delivery date
     */
    public ShipmentDto(Long shipmentId, String trackingNumber, Long orderId, String carrier, 
                     String shippingMethod, String status, BigDecimal shippingCost, 
                     LocalDate estimatedDeliveryDate) {
        this.shipmentId = shipmentId;
        this.trackingNumber = trackingNumber;
        this.orderId = orderId;
        this.carrier = carrier;
        this.shippingMethod = shippingMethod;
        this.status = status;
        this.shippingCost = shippingCost;
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    /**
     * Gets the shipment ID
     * 
     * @return The shipment ID
     */
    public Long getShipmentId() {
        return shipmentId;
    }

    /**
     * Sets the shipment ID
     * 
     * @param shipmentId The shipment ID to set
     */
    public void setShipmentId(Long shipmentId) {
        this.shipmentId = shipmentId;
    }

    /**
     * Gets the tracking number
     * 
     * @return The tracking number
     */
    public String getTrackingNumber() {
        return trackingNumber;
    }

    /**
     * Sets the tracking number
     * 
     * @param trackingNumber The tracking number to set
     */
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    /**
     * Gets the order ID
     * 
     * @return The order ID
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * Sets the order ID
     * 
     * @param orderId The order ID to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Gets the carrier
     * 
     * @return The carrier
     */
    public String getCarrier() {
        return carrier;
    }

    /**
     * Sets the carrier
     * 
     * @param carrier The carrier to set
     */
    public void setCarrier(String carrier) {
        this.carrier = carrier;
    }

    /**
     * Gets the shipping method
     * 
     * @return The shipping method
     */
    public String getShippingMethod() {
        return shippingMethod;
    }

    /**
     * Sets the shipping method
     * 
     * @param shippingMethod The shipping method to set
     */
    public void setShippingMethod(String shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    /**
     * Gets the status
     * 
     * @return The status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status
     * 
     * @param status The status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Updates the shipment status
     * 
     * @param status The new status to set
     */
    public void updateStatus(String status) {
        // TODO: Add validation for valid status transitions
        this.status = status;
    }

    /**
     * Gets the shipping cost
     * 
     * @return The shipping cost
     */
    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    /**
     * Sets the shipping cost
     * 
     * @param shippingCost The shipping cost to set
     */
    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    /**
     * Gets the estimated delivery date
     * 
     * @return The estimated delivery date
     */
    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }

    /**
     * Sets the estimated delivery date
     * 
     * @param estimatedDeliveryDate The estimated delivery date to set
     */
    public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    /**
     * Checks if shipment is delivered
     * 
     * @return true if the shipment status is "DELIVERED", false otherwise
     */
    public boolean isDelivered() {
        // FIXME: Should reference ShipmentStatus enum instead of hardcoding status strings
        return "DELIVERED".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "ShipmentDto{" +
                "shipmentId=" + shipmentId +
                ", trackingNumber='" + trackingNumber + '\'' +
                ", orderId=" + orderId +
                ", carrier='" + carrier + '\'' +
                ", shippingMethod='" + shippingMethod + '\'' +
                ", status='" + status + '\'' +
                ", shippingCost=" + shippingCost +
                ", estimatedDeliveryDate=" + estimatedDeliveryDate +
                '}';
    }
}