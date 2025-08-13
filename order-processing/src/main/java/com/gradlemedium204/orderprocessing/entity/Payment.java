package com.gradlemedium204.orderprocessing.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;

import com.gradlemedium204.common.entity.BaseEntity;
import com.gradlemedium204.orderprocessing.enums.PaymentStatus;

import lombok.EqualsAndHashCode;

/**
 * Payment entity storing payment information and transaction details for orders.
 * 
 * This entity represents a payment associated with an order in the system,
 * tracking payment references, amounts, methods, status, and transaction details.
 * It extends the BaseEntity which provides common attributes like ID and timestamps.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Entity
@Table(name = "payments")
@EqualsAndHashCode(callSuper = true)
public class Payment extends BaseEntity {

    /**
     * Unique payment reference number.
     * This is used as an external identifier for the payment.
     */
    @Column(name = "payment_reference", nullable = false, unique = true)
    private String paymentReference;
    
    /**
     * Order ID this payment is for.
     * Links the payment to its associated order.
     */
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    /**
     * Payment amount.
     * The monetary amount of the payment with decimal precision.
     */
    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    
    /**
     * Payment method used.
     * Examples: "CREDIT_CARD", "PAYPAL", "BANK_TRANSFER", etc.
     */
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;
    
    /**
     * Current payment status.
     * Tracks the state of the payment in its lifecycle.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PaymentStatus status;
    
    /**
     * External transaction identifier.
     * Used to track the payment in external payment processing systems.
     */
    @Column(name = "transaction_id")
    private String transactionId;
    
    /**
     * Date when payment was made.
     * Records when the payment transaction occurred.
     */
    @Column(name = "payment_date")
    private LocalDateTime paymentDate;
    
    /**
     * Default constructor.
     * Required by JPA.
     */
    public Payment() {
        // Default constructor
    }
    
    /**
     * Constructor with essential fields.
     * 
     * @param paymentReference Unique payment reference number
     * @param orderId Order ID this payment is for
     * @param amount Payment amount
     * @param paymentMethod Payment method used
     */
    public Payment(String paymentReference, Long orderId, BigDecimal amount, String paymentMethod) {
        this.paymentReference = paymentReference;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = PaymentStatus.PENDING; // Default status is PENDING
        this.paymentDate = LocalDateTime.now();
    }
    
    /**
     * Gets the payment reference.
     * 
     * @return The payment reference string
     */
    public String getPaymentReference() {
        return this.paymentReference;
    }
    
    /**
     * Sets the payment reference.
     * 
     * @param paymentReference The payment reference to set
     */
    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }
    
    /**
     * Gets the order ID.
     * 
     * @return The order ID
     */
    public Long getOrderId() {
        return this.orderId;
    }
    
    /**
     * Sets the order ID.
     * 
     * @param orderId The order ID to set
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
    
    /**
     * Gets the payment amount.
     * 
     * @return The payment amount
     */
    public BigDecimal getAmount() {
        return this.amount;
    }
    
    /**
     * Sets the payment amount.
     * 
     * @param amount The payment amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    /**
     * Gets the payment method.
     * 
     * @return The payment method
     */
    public String getPaymentMethod() {
        return this.paymentMethod;
    }
    
    /**
     * Sets the payment method.
     * 
     * @param paymentMethod The payment method to set
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    /**
     * Gets the transaction ID.
     * 
     * @return The transaction ID
     */
    public String getTransactionId() {
        return this.transactionId;
    }
    
    /**
     * Sets the transaction ID.
     * 
     * @param transactionId The transaction ID to set
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    /**
     * Gets the payment date.
     * 
     * @return The payment date
     */
    public LocalDateTime getPaymentDate() {
        return this.paymentDate;
    }
    
    /**
     * Sets the payment date.
     * 
     * @param paymentDate The payment date to set
     */
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
    
    /**
     * Gets the payment status.
     * 
     * @return The payment status
     */
    public PaymentStatus getStatus() {
        return this.status;
    }
    
    /**
     * Sets the payment status.
     * Updates the payment status and performs any necessary side effects based on the new status.
     * 
     * @param status The new payment status
     */
    public void setStatus(PaymentStatus status) {
        // Store the previous status for potential logging or event triggering
        PaymentStatus previousStatus = this.status;
        this.status = status;
        
        // If moving to COMPLETED status, ensure payment date is set
        if (status == PaymentStatus.COMPLETED && this.paymentDate == null) {
            this.paymentDate = LocalDateTime.now();
        }
        
        // TODO: Consider adding event publishing for status transitions
        
        // FIXME: Need to handle edge cases like transitioning from REFUNDED to COMPLETED
        // which should not be allowed
    }
    
    /**
     * Checks if payment is completed.
     * A completed payment has the status COMPLETED.
     * 
     * @return true if the payment status is COMPLETED, false otherwise
     */
    public boolean isCompleted() {
        return PaymentStatus.COMPLETED.equals(this.status);
    }
    
    /**
     * Validates if the payment information is complete and valid.
     * 
     * @return true if the payment has all required fields and valid data, false otherwise
     */
    public boolean isValid() {
        return paymentReference != null && !paymentReference.isEmpty() &&
               orderId != null &&
               amount != null && amount.compareTo(BigDecimal.ZERO) > 0 &&
               paymentMethod != null && !paymentMethod.isEmpty() &&
               status != null;
    }
    
    /**
     * Creates a string representation of the Payment object.
     * 
     * @return a string representation of the Payment
     */
    @Override
    public String toString() {
        return "Payment{" +
               "id=" + getId() +
               ", paymentReference='" + paymentReference + '\'' +
               ", orderId=" + orderId +
               ", amount=" + amount +
               ", paymentMethod='" + paymentMethod + '\'' +
               ", status=" + status +
               ", transactionId='" + transactionId + '\'' +
               ", paymentDate=" + paymentDate +
               '}';
    }
}