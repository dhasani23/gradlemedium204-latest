package com.gradlemedium204.orderprocessing.controller;

import com.gradlemedium204.orderprocessing.dto.PaymentDto;
import com.gradlemedium204.orderprocessing.enums.PaymentStatus;
import com.gradlemedium204.orderprocessing.exception.PaymentException;
import com.gradlemedium204.orderprocessing.service.PaymentService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * REST controller handling payment processing requests and payment status inquiries.
 * This controller provides endpoints for processing payments, checking payment status,
 * and processing refunds for orders.
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    private final PaymentService paymentService;
    
    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    /**
     * Processes payment for an order based on the provided payment request.
     * 
     * @param orderId ID of the order to be paid for
     * @param paymentRequest payment information containing amount, payment method, etc.
     * @return ResponseEntity with payment details and status
     */
    @PostMapping("/order/{orderId}")
    public ResponseEntity<PaymentDto> processPayment(
            @PathVariable Long orderId, 
            @RequestBody PaymentDto paymentRequest) {
        
        logger.info("Payment processing request received for order ID: {}", orderId);
        
        try {
            // Validate payment request
            if (paymentRequest == null) {
                logger.error("Payment request is null for order ID: {}", orderId);
                return ResponseEntity.badRequest().build();
            }
            
            // Set the order ID in the payment request if not already set
            if (paymentRequest.getOrderId() == null) {
                paymentRequest.setOrderId(orderId);
            } else if (!paymentRequest.getOrderId().equals(orderId)) {
                logger.error("Order ID mismatch between URL path ({}) and request body ({})", 
                        orderId, paymentRequest.getOrderId());
                return ResponseEntity.badRequest().build();
            }
            
            // Validate payment data
            if (!paymentService.validatePayment(paymentRequest)) {
                logger.error("Invalid payment data for order ID: {}", orderId);
                return ResponseEntity.badRequest().build();
            }
            
            // Process the payment
            PaymentDto processedPayment = paymentService.processPayment(
                    orderId,
                    paymentRequest.getAmount(),
                    paymentRequest.getPaymentMethod());
            
            logger.info("Payment processed successfully for order ID: {}", orderId);
            return ResponseEntity.ok(processedPayment);
            
        } catch (PaymentException e) {
            logger.error("Payment processing failed for order ID: {}", orderId, e);
            
            // Create error response
            PaymentDto errorResponse = PaymentDto.builder()
                    .orderId(orderId)
                    .status("FAILED")
                    .paymentDate(LocalDateTime.now())
                    .build();
                    
            // Return with error status
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } catch (Exception e) {
            logger.error("Unexpected error during payment processing for order ID: {}", orderId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Gets the status of a payment based on payment reference number.
     * 
     * @param paymentReference unique reference identifying the payment
     * @return ResponseEntity with payment details including status
     */
    @GetMapping("/status/{paymentReference}")
    public ResponseEntity<PaymentDto> getPaymentStatus(@PathVariable String paymentReference) {
        logger.info("Payment status request received for reference: {}", paymentReference);
        
        try {
            if (!StringUtils.hasText(paymentReference)) {
                logger.error("Payment reference is empty");
                return ResponseEntity.badRequest().build();
            }
            
            // Get payment status from service
            PaymentStatus status = paymentService.getPaymentStatus(paymentReference);
            
            // TODO: Implement mapping to full PaymentDto with PaymentMapper
            // For now, create a minimal DTO with available information
            PaymentDto paymentInfo = PaymentDto.builder()
                    .paymentReference(paymentReference)
                    .status(status.toString())
                    .build();
            
            logger.info("Payment status retrieved successfully for reference: {}", paymentReference);
            return ResponseEntity.ok(paymentInfo);
            
        } catch (PaymentException e) {
            logger.error("Failed to retrieve payment status for reference: {}", paymentReference, e);
            
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            logger.error("Unexpected error retrieving payment status for reference: {}", paymentReference, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Processes a payment refund request.
     * 
     * @param paymentReference reference identifying the payment to refund
     * @param amount amount to be refunded (can be partial)
     * @return ResponseEntity with payment details including updated status
     */
    @PostMapping("/refund/{paymentReference}")
    public ResponseEntity<PaymentDto> refundPayment(
            @PathVariable String paymentReference,
            @RequestBody(required = false) BigDecimal amount) {
        
        logger.info("Refund request received for payment reference: {}, amount: {}", 
                paymentReference, amount);
        
        try {
            if (!StringUtils.hasText(paymentReference)) {
                logger.error("Payment reference is empty");
                return ResponseEntity.badRequest().build();
            }
            
            // If amount is not provided, we need to retrieve the original payment to get the full amount
            // FIXME: Implement full refund logic when amount is not provided
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                logger.error("Invalid refund amount: {}", amount);
                return ResponseEntity.badRequest().build();
            }
            
            // Process the refund
            boolean refundSuccessful = paymentService.refundPayment(paymentReference, amount);
            
            if (refundSuccessful) {
                // TODO: Implement retrieval of updated payment information after refund
                // For now, create a minimal response
                PaymentDto refundResponse = PaymentDto.builder()
                        .paymentReference(paymentReference)
                        .amount(amount)
                        .status("REFUNDED")
                        .paymentDate(LocalDateTime.now())
                        .build();
                
                logger.info("Refund processed successfully for payment reference: {}", paymentReference);
                return ResponseEntity.ok(refundResponse);
            } else {
                logger.error("Refund processing failed for payment reference: {}", paymentReference);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            
        } catch (PaymentException e) {
            logger.error("Refund failed for payment reference: {}", paymentReference, e);
            
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            
            // Create error response
            PaymentDto errorResponse = PaymentDto.builder()
                    .paymentReference(paymentReference)
                    .status("REFUND_FAILED")
                    .build();
                    
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } catch (Exception e) {
            logger.error("Unexpected error during refund processing for reference: {}", paymentReference, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Exception handler for payment related exceptions.
     * 
     * @param e the payment exception
     * @return ResponseEntity with error details
     */
    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<String> handlePaymentException(PaymentException e) {
        logger.error("Payment exception caught in controller: {}", e.getMessage());
        
        HttpStatus status = e.getMessage().contains("not found") ? 
                HttpStatus.NOT_FOUND : HttpStatus.INTERNAL_SERVER_ERROR;
                
        return ResponseEntity.status(status).body(e.getMessage());
    }
}