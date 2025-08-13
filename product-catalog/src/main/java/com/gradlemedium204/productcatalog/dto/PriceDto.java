package com.gradlemedium204.productcatalog.dto;

import com.gradlemedium204.common.dto.BaseDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data transfer object for price information.
 * Represents pricing details for products including base price, sale price,
 * discount percentages and validity periods.
 */
public class PriceDto extends BaseDto {

    private static final long serialVersionUID = 1L;

    /**
     * Product identifier this price is associated with
     */
    private Long productId;

    /**
     * Base price of the product without any discounts
     */
    private BigDecimal basePrice;

    /**
     * Sale price of the product when discounts are applied
     */
    private BigDecimal salePrice;

    /**
     * Currency code (e.g., USD, EUR, GBP)
     */
    private String currency;

    /**
     * Discount percentage applied to the base price
     */
    private BigDecimal discountPercentage;

    /**
     * Date and time when this price becomes effective
     */
    private LocalDateTime effectiveDate;

    /**
     * Date and time when this price expires
     */
    private LocalDateTime expiryDate;

    /**
     * Default constructor
     */
    public PriceDto() {
        // Default constructor
    }

    /**
     * Constructor with id
     * @param id The price identifier
     */
    public PriceDto(Long id) {
        super(id);
    }

    /**
     * Get price ID
     * @return The price identifier
     */
    @Override
    public Long getId() {
        return super.getId();
    }

    /**
     * Set price ID
     * @param id The price identifier
     */
    @Override
    public void setId(Long id) {
        super.setId(id);
    }

    /**
     * Get product ID
     * @return The product identifier
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * Set product ID
     * @param productId The product identifier
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * Get base price
     * @return The base price
     */
    public BigDecimal getBasePrice() {
        return basePrice;
    }

    /**
     * Set base price
     * @param basePrice The base price
     */
    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    /**
     * Get sale price
     * @return The sale price
     */
    public BigDecimal getSalePrice() {
        return salePrice;
    }

    /**
     * Set sale price
     * @param salePrice The sale price
     */
    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    /**
     * Get currency
     * @return The currency code
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Set currency
     * @param currency The currency code
     */
    public void setCurrency(String currency) {
        this.currency = currency;
    }

    /**
     * Get discount percentage
     * @return The discount percentage
     */
    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    /**
     * Set discount percentage
     * @param discountPercentage The discount percentage
     */
    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    /**
     * Get effective date
     * @return The effective date
     */
    public LocalDateTime getEffectiveDate() {
        return effectiveDate;
    }

    /**
     * Set effective date
     * @param effectiveDate The effective date
     */
    public void setEffectiveDate(LocalDateTime effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    /**
     * Get expiry date
     * @return The expiry date
     */
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    /**
     * Set expiry date
     * @param expiryDate The expiry date
     */
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Get current price based on whether the product is on sale or not.
     * Returns the sale price if available and valid, otherwise returns the base price.
     * 
     * @return The current applicable price
     */
    public BigDecimal getCurrentPrice() {
        if (isOnSale()) {
            return salePrice;
        }
        return basePrice;
    }

    /**
     * Check if the product is currently on sale.
     * A product is considered on sale if:
     * 1. It has a sale price that is lower than the base price
     * 2. The current date is between the effective date and expiry date
     * 3. A discount percentage is applied
     * 
     * @return true if the product is on sale, false otherwise
     */
    public boolean isOnSale() {
        LocalDateTime now = LocalDateTime.now();
        boolean validTimeRange = (effectiveDate == null || now.isAfter(effectiveDate)) && 
                                 (expiryDate == null || now.isBefore(expiryDate));
        
        boolean hasSalePrice = salePrice != null && basePrice != null && 
                               salePrice.compareTo(basePrice) < 0;
        
        boolean hasDiscount = discountPercentage != null && 
                              discountPercentage.compareTo(BigDecimal.ZERO) > 0;
        
        return validTimeRange && (hasSalePrice || hasDiscount);
    }

    @Override
    public String toString() {
        return "PriceDto{" +
                "id=" + getId() +
                ", productId=" + productId +
                ", basePrice=" + basePrice +
                ", salePrice=" + salePrice +
                ", currency='" + currency + '\'' +
                ", discountPercentage=" + discountPercentage +
                ", effectiveDate=" + effectiveDate +
                ", expiryDate=" + expiryDate +
                ", currentPrice=" + getCurrentPrice() +
                ", onSale=" + isOnSale() +
                '}';
    }
}