package com.gradlemedium204.orderprocessing.repository;

import com.gradlemedium204.orderprocessing.entity.Payment;
import com.gradlemedium204.orderprocessing.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for payment data access operations and payment history queries.
 * This interface provides methods to access and manipulate Payment entities in the database.
 * It extends JpaRepository to inherit standard CRUD operations and adds custom query methods
 * for specific business requirements related to payment processing.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    /**
     * Finds all payments associated with a specific order.
     * This allows retrieving the complete payment history for an order, 
     * which is useful for order reconciliation and payment tracking.
     * 
     * @param orderId the ID of the order whose payments to find
     * @return a list of payments for the specified order
     */
    List<Payment> findByOrderId(Long orderId);
    
    /**
     * Finds a payment by its reference number.
     * Payment references are unique identifiers used for external tracking and 
     * reconciliation with payment processors.
     * 
     * @param paymentReference the payment reference number to search for
     * @return an Optional containing the payment if found, or empty if not found
     */
    Optional<Payment> findByPaymentReference(String paymentReference);
    
    /**
     * Finds all payments with a specific status.
     * This is useful for batch processing of payments in a particular state,
     * such as finding all pending payments for processing.
     * 
     * @param status the payment status to filter by
     * @return a list of payments with the specified status
     */
    List<Payment> findByStatus(PaymentStatus status);
    
    /**
     * Finds a payment by its transaction ID.
     * Transaction IDs are provided by external payment processors and are used 
     * for tracking the payment in their systems.
     * 
     * @param transactionId the transaction ID to search for
     * @return an Optional containing the payment if found, or empty if not found
     */
    Optional<Payment> findByTransactionId(String transactionId);
    
    /**
     * Finds all payments for a specific order with a given status.
     * Useful for identifying specific payment states within an order's history.
     * 
     * @param orderId the ID of the order whose payments to find
     * @param status the payment status to filter by
     * @return a list of payments for the specified order with the given status
     */
    List<Payment> findByOrderIdAndStatus(Long orderId, PaymentStatus status);
    
    /**
     * Checks if a completed payment exists for a specific order.
     * This is useful for validating if an order has been paid before processing.
     * 
     * @param orderId the ID of the order to check
     * @param status typically COMPLETED status
     * @return true if the order has a payment with the specified status, false otherwise
     */
    boolean existsByOrderIdAndStatus(Long orderId, PaymentStatus status);
    
    /**
     * Counts the number of payments with a specific status.
     * Useful for reporting and monitoring payment processing metrics.
     * 
     * @param status the payment status to count
     * @return the number of payments with the specified status
     */
    long countByStatus(PaymentStatus status);
    
    /**
     * Checks if a payment with the given reference already exists.
     * Used to prevent duplicate payment processing.
     * 
     * @param paymentReference the payment reference to check
     * @return true if a payment with the reference exists, false otherwise
     */
    boolean existsByPaymentReference(String paymentReference);
    
    /**
     * Checks if a payment with the given transaction ID already exists.
     * Used to prevent duplicate payment processing from external systems.
     * 
     * @param transactionId the transaction ID to check
     * @return true if a payment with the transaction ID exists, false otherwise
     * 
     * TODO: Consider adding additional validation for duplicate transaction detection
     */
    boolean existsByTransactionId(String transactionId);
}