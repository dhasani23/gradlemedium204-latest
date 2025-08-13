package com.gradlemedium204.orderprocessing.service;

import com.gradlemedium204.orderprocessing.dto.PaymentDto;
import com.gradlemedium204.orderprocessing.entity.Payment;
import com.gradlemedium204.orderprocessing.enums.PaymentStatus;
import com.gradlemedium204.orderprocessing.exception.PaymentException;
import com.gradlemedium204.orderprocessing.mapper.PaymentMapper;
import com.gradlemedium204.orderprocessing.repository.PaymentRepository;
import com.gradlemedium204.awsintegration.service.SnsService;
import com.gradlemedium204.orderprocessing.constants.OrderProcessingConstants;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class handling payment processing, validation, and payment status management.
 * This service is responsible for processing payments for orders, validating payment data,
 * managing payment status, and handling payment refunds.
 */
@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    private static final String PAYMENT_ERROR_MESSAGE = "Payment processing failed for order ID: ";
    private static final String PAYMENT_NOT_FOUND_ERROR = "Payment not found with reference: ";
    private static final BigDecimal MAX_PAYMENT_AMOUNT = new BigDecimal("100000.00");
    
    private final PaymentRepository paymentRepository;
    private final SnsService snsService;
    private final PaymentMapper paymentMapper;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository, SnsService snsService, PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.snsService = snsService;
        this.paymentMapper = paymentMapper;
    }

    /**
     * Processes payment for an order with the specified amount and payment method.
     * Creates a payment record, performs validation, and updates payment status.
     *
     * @param orderId       the ID of the order being paid for
     * @param amount        the payment amount
     * @param paymentMethod the payment method used (e.g., CREDIT_CARD, PAYPAL, etc.)
     * @return PaymentDto containing payment details
     * @throws PaymentException if payment processing fails
     */
    @Transactional
    public PaymentDto processPayment(Long orderId, BigDecimal amount, String paymentMethod) {
        logger.info("Processing payment for order ID: {}, amount: {}, method: {}", orderId, amount, paymentMethod);
        
        try {
            // Validate input parameters
            if (orderId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || 
                    !StringUtils.hasText(paymentMethod)) {
                throw new PaymentException("Invalid payment parameters");
            }
            
            // Create payment entity
            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setAmount(amount);
            payment.setPaymentMethod(paymentMethod);
            payment.setPaymentReference(generatePaymentReference());
            payment.setStatus(PaymentStatus.PROCESSING);
            payment.setPaymentDate(LocalDateTime.now());
            
            // Save initial payment record
            Payment savedPayment = paymentRepository.save(payment);
            
            // Simulate actual payment processing with external gateway
            boolean paymentSuccessful = processPaymentWithGateway(orderId, amount, paymentMethod);
            
            if (paymentSuccessful) {
                // Update payment status to completed
                savedPayment.setStatus(PaymentStatus.COMPLETED);
                savedPayment.setTransactionId(generateTransactionId());
                Payment updatedPayment = paymentRepository.save(savedPayment);
                
                // Notify about successful payment
                notifyPaymentProcessed(updatedPayment, true);
                
                logger.info("Payment processed successfully for order ID: {}, reference: {}", 
                        orderId, updatedPayment.getPaymentReference());
                
                return paymentMapper.toDto(updatedPayment);
            } else {
                // Update payment status to failed
                savedPayment.setStatus(PaymentStatus.FAILED);
                Payment updatedPayment = paymentRepository.save(savedPayment);
                
                // Notify about failed payment
                notifyPaymentProcessed(updatedPayment, false);
                
                logger.error("Payment processing failed for order ID: {}", orderId);
                throw new PaymentException(PAYMENT_ERROR_MESSAGE + orderId);
            }
        } catch (Exception e) {
            if (!(e instanceof PaymentException)) {
                logger.error("Unexpected error during payment processing for order ID: {}", orderId, e);
            }
            throw new PaymentException(PAYMENT_ERROR_MESSAGE + orderId, e);
        }
    }

    /**
     * Gets the current status of a payment using its payment reference.
     *
     * @param paymentReference the unique payment reference
     * @return the current PaymentStatus
     * @throws PaymentException if payment not found
     */
    public PaymentStatus getPaymentStatus(String paymentReference) {
        logger.info("Getting payment status for reference: {}", paymentReference);
        
        if (!StringUtils.hasText(paymentReference)) {
            throw new PaymentException("Payment reference cannot be empty");
        }
        
        Optional<Payment> paymentOpt = paymentRepository.findByPaymentReference(paymentReference);
        
        if (!paymentOpt.isPresent()) {
            logger.error("Payment not found with reference: {}", paymentReference);
            throw new PaymentException(PAYMENT_NOT_FOUND_ERROR + paymentReference);
        }
        
        Payment payment = paymentOpt.get();
        logger.info("Payment status for reference {}: {}", paymentReference, payment.getStatus());
        
        return payment.getStatus();
    }

    /**
     * Processes refund for a payment with the specified amount.
     *
     * @param paymentReference the payment reference to refund
     * @param amount          the refund amount (can be partial)
     * @return true if refund was successful, false otherwise
     * @throws PaymentException if refund processing fails
     */
    @Transactional
    public boolean refundPayment(String paymentReference, BigDecimal amount) {
        logger.info("Processing refund for payment reference: {}, amount: {}", paymentReference, amount);
        
        if (!StringUtils.hasText(paymentReference) || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new PaymentException("Invalid refund parameters");
        }
        
        Optional<Payment> paymentOpt = paymentRepository.findByPaymentReference(paymentReference);
        
        if (!paymentOpt.isPresent()) {
            logger.error(PAYMENT_NOT_FOUND_ERROR + paymentReference);
            throw new PaymentException(PAYMENT_NOT_FOUND_ERROR + paymentReference);
        }
        
        Payment payment = paymentOpt.get();
        
        // Verify payment is completed and can be refunded
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            logger.error("Cannot refund payment with status: {}", payment.getStatus());
            throw new PaymentException("Only completed payments can be refunded");
        }
        
        // Verify refund amount is valid
        if (amount.compareTo(payment.getAmount()) > 0) {
            logger.error("Refund amount {} exceeds original payment amount {}", amount, payment.getAmount());
            throw new PaymentException("Refund amount cannot exceed original payment amount");
        }
        
        try {
            // Process refund with payment gateway
            boolean refundSuccessful = processRefundWithGateway(paymentReference, amount);
            
            if (refundSuccessful) {
                // Update payment status
                payment.setStatus(PaymentStatus.REFUNDED);
                paymentRepository.save(payment);
                
                // Notify about refund
                notifyRefundProcessed(payment, amount);
                
                logger.info("Refund processed successfully for payment reference: {}", paymentReference);
                return true;
            } else {
                logger.error("Refund processing failed for payment reference: {}", paymentReference);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error processing refund for payment reference: {}", paymentReference, e);
            throw new PaymentException("Refund processing failed: " + e.getMessage(), e);
        }
    }

    /**
     * Validates payment data and ensures it meets business constraints.
     *
     * @param paymentDto the payment data to validate
     * @return true if payment data is valid, false otherwise
     */
    public boolean validatePayment(PaymentDto paymentDto) {
        logger.debug("Validating payment: {}", paymentDto);
        
        if (paymentDto == null) {
            logger.warn("Payment validation failed: Payment data is null");
            return false;
        }
        
        // Validate order ID
        if (paymentDto.getOrderId() == null || paymentDto.getOrderId() <= 0) {
            logger.warn("Payment validation failed: Invalid order ID");
            return false;
        }
        
        // Validate amount
        if (paymentDto.getAmount() == null || 
                paymentDto.getAmount().compareTo(BigDecimal.ZERO) <= 0 ||
                paymentDto.getAmount().compareTo(MAX_PAYMENT_AMOUNT) > 0) {
            logger.warn("Payment validation failed: Invalid amount");
            return false;
        }
        
        // Validate payment method
        if (!StringUtils.hasText(paymentDto.getPaymentMethod()) || 
                !isValidPaymentMethod(paymentDto.getPaymentMethod())) {
            logger.warn("Payment validation failed: Invalid payment method");
            return false;
        }
        
        logger.debug("Payment validation successful");
        return true;
    }

    /**
     * Generates a unique payment reference.
     *
     * @return a unique payment reference string
     */
    private String generatePaymentReference() {
        return "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * Generates a unique transaction ID for external payment processor.
     *
     * @return a unique transaction ID
     */
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }
    
    /**
     * Checks if the provided payment method is valid.
     *
     * @param paymentMethod the payment method to validate
     * @return true if valid payment method, false otherwise
     */
    private boolean isValidPaymentMethod(String paymentMethod) {
        // TODO: Implement validation against supported payment methods
        // For now, accept common payment methods
        return paymentMethod.equalsIgnoreCase("CREDIT_CARD") || 
               paymentMethod.equalsIgnoreCase("DEBIT_CARD") ||
               paymentMethod.equalsIgnoreCase("PAYPAL") ||
               paymentMethod.equalsIgnoreCase("BANK_TRANSFER");
    }
    
    /**
     * Processes payment through external payment gateway.
     * This is a simplified simulation of payment processing.
     *
     * @param orderId the order ID
     * @param amount the payment amount
     * @param paymentMethod the payment method
     * @return true if payment processing is successful
     */
    private boolean processPaymentWithGateway(Long orderId, BigDecimal amount, String paymentMethod) {
        // FIXME: Implement actual payment gateway integration
        logger.info("Simulating payment processing with gateway for order: {}", orderId);
        
        // Simulate payment processing delay
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simulate successful payment with 95% success rate
        return Math.random() > 0.05;
    }
    
    /**
     * Processes refund through external payment gateway.
     * This is a simplified simulation of refund processing.
     *
     * @param paymentReference the payment reference
     * @param amount the refund amount
     * @return true if refund processing is successful
     */
    private boolean processRefundWithGateway(String paymentReference, BigDecimal amount) {
        // FIXME: Implement actual refund gateway integration
        logger.info("Simulating refund processing with gateway for payment: {}", paymentReference);
        
        // Simulate refund processing delay
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simulate successful refund with 90% success rate
        return Math.random() > 0.1;
    }
    
    /**
     * Notifies interested systems about payment processing result through SNS.
     *
     * @param payment the payment that was processed
     * @param successful whether the payment was successful
     */
    private void notifyPaymentProcessed(Payment payment, boolean successful) {
        try {
            String status = successful ? "COMPLETED" : "FAILED";
            String message = String.format(
                    "{\"paymentReference\":\"%s\",\"orderId\":%d,\"amount\":%s,\"status\":\"%s\",\"timestamp\":\"%s\"}",
                    payment.getPaymentReference(), 
                    payment.getOrderId(),
                    payment.getAmount(),
                    status,
                    payment.getPaymentDate());
            
            String subject = successful ? 
                    "Payment Completed for Order " + payment.getOrderId() :
                    "Payment Failed for Order " + payment.getOrderId();
            
            snsService.publishWithSubject(
                    OrderProcessingConstants.PAYMENT_PROCESSED_TOPIC,
                    subject,
                    message);
            
            logger.debug("Payment notification sent via SNS");
        } catch (Exception e) {
            // Don't fail the payment processing if notification fails
            logger.error("Failed to send payment notification", e);
        }
    }
    
    /**
     * Notifies interested systems about refund processing through SNS.
     *
     * @param payment the payment that was refunded
     * @param refundAmount the amount refunded
     */
    private void notifyRefundProcessed(Payment payment, BigDecimal refundAmount) {
        try {
            String message = String.format(
                    "{\"paymentReference\":\"%s\",\"orderId\":%d,\"refundAmount\":%s,\"timestamp\":\"%s\"}",
                    payment.getPaymentReference(), 
                    payment.getOrderId(),
                    refundAmount,
                    LocalDateTime.now());
            
            String subject = "Refund Processed for Order " + payment.getOrderId();
            
            snsService.publishWithSubject(
                    OrderProcessingConstants.PAYMENT_PROCESSED_TOPIC,
                    subject,
                    message);
            
            logger.debug("Refund notification sent via SNS");
        } catch (Exception e) {
            logger.error("Failed to send refund notification", e);
        }
    }
}