package com.gradlemedium204.orderprocessing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data transfer object for payment information exchange.
 * 
 * This class represents the payment information that is transferred between different layers
 * of the application, particularly between the service layer and controllers/clients.
 * It contains all necessary information about a payment without exposing the internal
 * entity structure.
 */
public class PaymentDto {
    
    /**
     * Unique identifier for the payment
     */
    private Long paymentId;
    
    /**
     * Payment reference number, often provided by the payment processor
     */
    private String paymentReference;
    
    /**
     * Order ID associated with this payment
     */
    private Long orderId;
    
    /**
     * Payment amount
     */
    private BigDecimal amount;
    
    /**
     * Payment method used (e.g., CREDIT_CARD, PAYPAL, BANK_TRANSFER)
     */
    private String paymentMethod;
    
    /**
     * Current payment status
     * Should align with PaymentStatus enum values
     */
    private String status;
    
    /**
     * Date and time when the payment was processed
     */
    private LocalDateTime paymentDate;
    
    /**
     * Default constructor
     */
    public PaymentDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param paymentId Unique identifier for the payment
     * @param paymentReference Payment reference number
     * @param orderId Order ID associated with this payment
     * @param amount Payment amount
     * @param paymentMethod Payment method used
     * @param status Current payment status
     * @param paymentDate Date and time when the payment was processed
     */
    public PaymentDto(Long paymentId, String paymentReference, Long orderId, BigDecimal amount,
                     String paymentMethod, String status, LocalDateTime paymentDate) {
        this.paymentId = paymentId;
        this.paymentReference = paymentReference;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.paymentDate = paymentDate;
    }
    
    /**
     * Gets the payment ID
     * 
     * @return the payment ID
     */
    public Long getPaymentId() {
        return paymentId;
    }
    
    /**
     * Sets the payment ID
     * 
     * @param paymentId the payment ID to set
     */
    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }
    
    /**
     * Gets the payment reference number
     * 
     * @return the payment reference number
     */
    public String getPaymentReference() {
        return paymentReference;
    }
    
    /**
     * Sets the payment reference number
     * 
     * @param paymentReference the payment reference number to set
     */
    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
    
    /**
     * Gets the order ID associated with this payment
     * 
     * @return the order ID
     */
    public Long getOrderId() {
        return orderId;
    }
    
    /**
     * Sets the order ID associated with this payment
     * 
     * @param orderId the order ID to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    /**
     * Gets the payment amount
     * 
     * @return the payment amount
     */
    public BigDecimal getAmount() {
        return amount;
    }
    
    /**
     * Sets the payment amount
     * 
     * @param amount the payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    /**
     * Gets the payment method
     * 
     * @return the payment method
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }
    
    /**
     * Sets the payment method
     * 
     * @param paymentMethod the payment method to set
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * Gets the payment status
     * 
     * @return the payment status
     */
    public String getStatus() {
        return status;
    }
    
    /**
     * Sets the payment status
     * 
     * @param status the payment status to set
     */
    public void setStatus(String status) {
        this.status = status;
    }
    
    /**
     * Gets the payment date
     * 
     * @return the payment date
     */
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
    
    /**
     * Sets the payment date
     * 
     * @param paymentDate the payment date to set
     */
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    /**
     * Checks if payment is completed
     * 
     * @return true if payment status is "COMPLETED", false otherwise
     */
    public boolean isCompleted() {
        // Check if the status is "COMPLETED"
        return "COMPLETED".equals(status);
    }
    
    /**
     * Creates a string representation of the payment data
     * 
     * @return string representation of this payment
     */
    @Override
    public String toString() {
        return "PaymentDto{" +
                "paymentId=" + paymentId +
                ", paymentReference='" + paymentReference + '\'' +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", status='" + status + '\'' +
                ", paymentDate=" + paymentDate +
                '}';
    }
    
    /**
     * Creates a builder for PaymentDto
     * 
     * @return new builder instance
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Builder class for creating PaymentDto instances in a fluent manner
     */
    public static class Builder {
        private Long paymentId;
        private String paymentReference;
        private Long orderId;
        private BigDecimal amount;
        private String paymentMethod;
        private String status;
        private LocalDateTime paymentDate;
        
        /**
         * Sets the payment ID
         * 
         * @param paymentId the payment ID
         * @return this builder instance
         */
        public Builder paymentId(Long paymentId) {
            this.paymentId = paymentId;
            return this;
        }
        
        /**
         * Sets the payment reference number
         * 
         * @param paymentReference the payment reference number
         * @return this builder instance
         */
        public Builder paymentReference(String paymentReference) {
            this.paymentReference = paymentReference;
            return this;
        }
        
        /**
         * Sets the order ID
         * 
         * @param orderId the order ID
         * @return this builder instance
         */
        public Builder orderId(Long orderId) {
            this.orderId = orderId;
            return this;
        }
        
        /**
         * Sets the payment amount
         * 
         * @param amount the payment amount
         * @return this builder instance
         */
        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }
        
        /**
         * Sets the payment method
         * 
         * @param paymentMethod the payment method
         * @return this builder instance
         */
        public Builder paymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }
        
        /**
         * Sets the payment status
         * 
         * @param status the payment status
         * @return this builder instance
         */
        public Builder status(String status) {
            this.status = status;
            return this;
        }
        
        /**
         * Sets the payment date
         * 
         * @param paymentDate the payment date
         * @return this builder instance
         */
        public Builder paymentDate(LocalDateTime paymentDate) {
            this.paymentDate = paymentDate;
            return this;
        }
        
        /**
         * Builds a new PaymentDto instance with the values set in this builder
         * 
         * @return new PaymentDto instance
         */
        public PaymentDto build() {
            return new PaymentDto(
                    paymentId, 
                    paymentReference, 
                    orderId, 
                    amount, 
                    paymentMethod, 
                    status, 
                    paymentDate
            );
        }
    }
}