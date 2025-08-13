package com.gradlemedium204.orderprocessing.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.gradlemedium204.orderprocessing.entity.Payment;
import com.gradlemedium204.orderprocessing.dto.PaymentDto;
import com.gradlemedium204.orderprocessing.enums.PaymentStatus;

/**
 * Mapper class for converting between Payment entities and DTOs.
 * 
 * This class provides methods to convert Payment entities to PaymentDtos and vice versa,
 * facilitating the translation between the domain model and the data transfer objects
 * used for communication with the service layer and controllers.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public class PaymentMapper {
    
    /**
     * Converts a Payment entity to PaymentDto.
     * 
     * @param payment the Payment entity to convert
     * @return the converted PaymentDto or null if payment is null
     */
    public PaymentDto toDto(Payment payment) {
        if (payment == null) {
            return null;
        }
        
        return PaymentDto.builder()
                .paymentId(payment.getId())
                .paymentReference(payment.getPaymentReference())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus() != null ? payment.getStatus().name() : null)
                .paymentDate(payment.getPaymentDate())
                .build();
    }
    
    /**
     * Converts a PaymentDto to Payment entity.
     * 
     * @param paymentDto the PaymentDto to convert
     * @return the converted Payment entity or null if paymentDto is null
     */
    public Payment toEntity(PaymentDto paymentDto) {
        if (paymentDto == null) {
            return null;
        }
        
        Payment payment = new Payment();
        
        // Set the ID only if it's available from the DTO
        if (paymentDto.getPaymentId() != null) {
            payment.setId(paymentDto.getPaymentId());
        }
        
        payment.setPaymentReference(paymentDto.getPaymentReference());
        payment.setOrderId(paymentDto.getOrderId());
        payment.setAmount(paymentDto.getAmount());
        payment.setPaymentMethod(paymentDto.getPaymentMethod());
        
        // Convert status string to enum
        if (paymentDto.getStatus() != null && !paymentDto.getStatus().isEmpty()) {
            try {
                payment.setStatus(PaymentStatus.valueOf(paymentDto.getStatus()));
            } catch (IllegalArgumentException e) {
                // FIXME: Improve error handling for invalid payment status
                payment.setStatus(PaymentStatus.PENDING); // Default to PENDING if invalid
            }
        }
        
        payment.setPaymentDate(paymentDto.getPaymentDate());
        
        return payment;
    }
    
    /**
     * Converts a list of Payment entities to a list of PaymentDtos.
     * 
     * @param payments the list of Payment entities to convert
     * @return a list of converted PaymentDtos, never null but may be empty
     */
    public List<PaymentDto> toDtoList(List<Payment> payments) {
        if (payments == null) {
            return new ArrayList<>();
        }
        
        return payments.stream()
                .filter(Objects::nonNull)
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Converts a list of PaymentDtos to a list of Payment entities.
     * This is a utility method for batch conversion of DTOs to entities.
     * 
     * @param paymentDtos the list of PaymentDtos to convert
     * @return a list of converted Payment entities, never null but may be empty
     * @throws IllegalArgumentException if conversion fails due to invalid data
     * 
     * TODO: Add validation for required fields before conversion
     */
    public List<Payment> toEntityList(List<PaymentDto> paymentDtos) {
        if (paymentDtos == null) {
            return new ArrayList<>();
        }
        
        return paymentDtos.stream()
                .filter(Objects::nonNull)
                .map(this::toEntity)
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing Payment entity with data from a PaymentDto.
     * This method is useful when you want to update an entity without creating a new instance.
     * 
     * @param payment the Payment entity to update
     * @param paymentDto the PaymentDto containing the new data
     * @return the updated Payment entity
     * @throws IllegalArgumentException if either parameter is null
     */
    public Payment updateEntityFromDto(Payment payment, PaymentDto paymentDto) {
        if (payment == null || paymentDto == null) {
            throw new IllegalArgumentException("Both payment entity and DTO must be non-null");
        }
        
        // Don't update the ID - that should remain constant
        
        // Update fields if they are present in the DTO (non-null)
        if (paymentDto.getPaymentReference() != null) {
            payment.setPaymentReference(paymentDto.getPaymentReference());
        }
        
        if (paymentDto.getOrderId() != null) {
            payment.setOrderId(paymentDto.getOrderId());
        }
        
        if (paymentDto.getAmount() != null) {
            payment.setAmount(paymentDto.getAmount());
        }
        
        if (paymentDto.getPaymentMethod() != null) {
            payment.setPaymentMethod(paymentDto.getPaymentMethod());
        }
        
        if (paymentDto.getStatus() != null && !paymentDto.getStatus().isEmpty()) {
            try {
                payment.setStatus(PaymentStatus.valueOf(paymentDto.getStatus()));
            } catch (IllegalArgumentException e) {
                // FIXME: Better exception handling needed here for invalid status
                // Currently we just ignore invalid status values
            }
        }
        
        if (paymentDto.getPaymentDate() != null) {
            payment.setPaymentDate(paymentDto.getPaymentDate());
        }
        
        return payment;
    }
}