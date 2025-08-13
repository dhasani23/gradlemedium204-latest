package com.gradlemedium204.productcatalog.service;

import com.gradlemedium204.productcatalog.dto.PriceDto;
import com.gradlemedium204.productcatalog.mapper.PriceMapper;
import com.gradlemedium204.productcatalog.model.Price;
import com.gradlemedium204.productcatalog.model.Product;
import com.gradlemedium204.productcatalog.repository.PriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for price calculation and management.
 * Provides functionality for creating, updating, and retrieving product prices,
 * as well as calculating final prices with discounts.
 */
@Service
public class PriceService {

    private final PriceRepository priceRepository;
    private final PriceMapper priceMapper;

    /**
     * Constructor for dependency injection.
     *
     * @param priceRepository Repository for price data access
     * @param priceMapper Mapper for conversion between Price entity and PriceDto
     */
    @Autowired
    public PriceService(PriceRepository priceRepository, PriceMapper priceMapper) {
        this.priceRepository = priceRepository;
        this.priceMapper = priceMapper;
    }

    /**
     * Create a new price.
     *
     * @param priceDto The price data to create
     * @return The created price as a DTO
     */
    @Transactional
    public PriceDto createPrice(PriceDto priceDto) {
        // Validate price data
        validatePrice(priceDto);
        
        // Convert DTO to entity
        Price price = priceMapper.toEntity(priceDto);
        
        // Set creation timestamp
        if (price.getEffectiveDate() == null) {
            price.setEffectiveDate(LocalDateTime.now());
        }
        
        // Save price
        Price savedPrice = priceRepository.save(price);
        
        // Return mapped DTO
        return priceMapper.toDto(savedPrice);
    }

    /**
     * Update an existing price.
     *
     * @param id The ID of the price to update
     * @param priceDto The updated price data
     * @return The updated price as a DTO
     * @throws NoSuchElementException if price with the given ID is not found
     */
    @Transactional
    public PriceDto updatePrice(Long id, PriceDto priceDto) {
        // Find existing price
        Price existingPrice = priceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Price not found with id: " + id));
        
        // Validate price data
        validatePrice(priceDto);
        
        // Map DTO to entity, preserving the ID
        Price updatedPrice = priceMapper.toEntity(priceDto);
        updatedPrice.setId(id);
        
        // Update the last modified timestamp
        updatedPrice.setUpdatedAt(LocalDateTime.now());
        
        // Save updated price
        Price savedPrice = priceRepository.save(updatedPrice);
        
        // Return mapped DTO
        return priceMapper.toDto(savedPrice);
    }

    /**
     * Get the current price for a product.
     *
     * @param productId The product ID
     * @return The current price as a DTO
     * @throws NoSuchElementException if no active price is found for the product
     */
    @Transactional(readOnly = true)
    public PriceDto getCurrentPrice(Long productId) {
        // Create a product reference without loading the entire product
        Product product = new Product();
        product.setId(productId);
        
        // Find the current price for the product
        Price currentPrice = priceRepository.findCurrentPriceByProduct(product)
                .orElseThrow(() -> new NoSuchElementException("No active price found for product with id: " + productId));
        
        // Return mapped DTO
        return priceMapper.toDto(currentPrice);
    }

    /**
     * Get the price history for a product, sorted by effective date (newest first).
     *
     * @param productId The product ID
     * @return List of price DTOs representing the price history
     */
    @Transactional(readOnly = true)
    public List<PriceDto> getPriceHistory(Long productId) {
        // Create a product reference without loading the entire product
        Product product = new Product();
        product.setId(productId);
        
        // Find all prices for the product
        List<Price> prices = priceRepository.findByProduct(product);
        
        // Sort by effective date (newest first) and convert to DTOs
        return prices.stream()
                .sorted(Comparator.comparing(Price::getEffectiveDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(priceMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Calculate the final price for a product with quantity discounts.
     * This method applies any active discount and additional quantity-based discounts.
     *
     * @param productId The product ID
     * @param quantity The quantity being purchased
     * @return The final calculated price
     * @throws NoSuchElementException if no active price is found for the product
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateFinalPrice(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        
        // Get current price
        PriceDto currentPrice = getCurrentPrice(productId);
        
        // Start with the effective price (already includes any standard discounts)
        BigDecimal unitPrice = currentPrice.getSalePrice() != null && 
                               currentPrice.getSalePrice().compareTo(currentPrice.getBasePrice()) < 0 
                               ? currentPrice.getSalePrice() 
                               : currentPrice.getBasePrice();
        
        // Apply quantity-based discounts
        BigDecimal discountedPrice = applyQuantityDiscount(unitPrice, quantity);
        
        // Calculate final price (unit price × quantity)
        BigDecimal finalPrice = discountedPrice.multiply(BigDecimal.valueOf(quantity));
        
        // Round to 2 decimal places
        return finalPrice.setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Apply quantity-based discounts to the unit price.
     * The discount increases with larger quantities.
     *
     * @param unitPrice The original unit price
     * @param quantity The quantity being purchased
     * @return The discounted unit price
     */
    private BigDecimal applyQuantityDiscount(BigDecimal unitPrice, Integer quantity) {
        // Apply tiered quantity discounts
        if (quantity >= 100) {
            // 15% discount for quantities of 100+
            return unitPrice.multiply(BigDecimal.valueOf(0.85));
        } else if (quantity >= 50) {
            // 10% discount for quantities of 50-99
            return unitPrice.multiply(BigDecimal.valueOf(0.90));
        } else if (quantity >= 20) {
            // 7% discount for quantities of 20-49
            return unitPrice.multiply(BigDecimal.valueOf(0.93));
        } else if (quantity >= 10) {
            // 5% discount for quantities of 10-19
            return unitPrice.multiply(BigDecimal.valueOf(0.95));
        }
        
        // No additional discount for small quantities
        return unitPrice;
    }
    
    /**
     * Validate price data.
     *
     * @param priceDto The price data to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validatePrice(PriceDto priceDto) {
        if (priceDto == null) {
            throw new IllegalArgumentException("Price data cannot be null");
        }
        
        if (priceDto.getProductId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        
        if (priceDto.getBasePrice() == null) {
            throw new IllegalArgumentException("Base price is required");
        }
        
        if (priceDto.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base price must be greater than zero");
        }
        
        if (priceDto.getCurrency() == null || priceDto.getCurrency().trim().isEmpty()) {
            throw new IllegalArgumentException("Currency is required");
        }
        
        // Check if sale price is valid when provided
        if (priceDto.getSalePrice() != null && priceDto.getSalePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Sale price must be greater than zero");
        }
        
        // Validate date range
        if (priceDto.getEffectiveDate() != null && priceDto.getExpiryDate() != null && 
            priceDto.getEffectiveDate().isAfter(priceDto.getExpiryDate())) {
            throw new IllegalArgumentException("Effective date cannot be after expiry date");
        }
        
        // TODO: Add more advanced validation rules such as currency format validation
    }
    
    /**
     * Check if a product has any active sales.
     *
     * @param productId The product ID
     * @return true if the product has active sales, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean hasActiveSalePrice(Long productId) {
        Product product = new Product();
        product.setId(productId);
        return priceRepository.hasActiveSalePrice(product);
    }
    
    // FIXME: Need to implement currency conversion for multi-currency pricing
    // This would require integration with an external exchange rate service
}