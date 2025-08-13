package com.gradlemedium204.productcatalog.model;

import com.gradlemedium204.common.entity.BaseEntity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Price entity representing product pricing information with currency and discount details.
 * This class manages all aspects of product pricing, including base price, sale price, discounts,
 * and price effective/expiry dates.
 */
@Entity
@Table(name = "prices")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class Price extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "base_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "sale_price", precision = 19, scale = 2)
    private BigDecimal salePrice;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(name = "effective_date")
    private LocalDateTime effectiveDate;

    @Column(name = "expiry_date")
    private LocalDateTime expiryDate;

    /**
     * Get the current effective price based on whether a sale price exists.
     * If the sale price is set and the product is on sale, returns the sale price.
     * Otherwise returns the base price.
     * 
     * @return The current effective price
     */
    public BigDecimal getCurrentPrice() {
        if (isOnSale() && salePrice != null) {
            return salePrice;
        }
        return basePrice;
    }

    /**
     * Calculate the discount amount based on the base price and discount percentage.
     * 
     * @return The discount amount
     */
    public BigDecimal calculateDiscount() {
        if (discountPercentage == null || basePrice == null) {
            return BigDecimal.ZERO;
        }
        
        return basePrice.multiply(discountPercentage.divide(new BigDecimal("100")));
    }

    /**
     * Check if the product is currently on sale.
     * A product is considered on sale if the sale price exists, is less than the base price,
     * and the price is currently active.
     * 
     * @return true if the product is on sale, false otherwise
     */
    public boolean isOnSale() {
        return salePrice != null && 
               basePrice.compareTo(salePrice) > 0 && 
               isPriceActive();
    }

    /**
     * Check if the price is currently active based on effective and expiry dates.
     * A price is active if the current date is after or equal to the effective date
     * and before the expiry date (if set).
     * 
     * @return true if the price is active, false otherwise
     */
    public boolean isPriceActive() {
        LocalDateTime now = LocalDateTime.now();
        
        boolean afterEffectiveDate = effectiveDate == null || !now.isBefore(effectiveDate);
        boolean beforeExpiryDate = expiryDate == null || now.isBefore(expiryDate);
        
        return afterEffectiveDate && beforeExpiryDate;
    }
    
    /**
     * Sets the sale price and automatically calculates the discount percentage.
     * 
     * @param salePrice The sale price to set
     */
    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
        
        // FIXME: Handle potential divide by zero if basePrice is zero
        if (basePrice != null && salePrice != null && basePrice.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discount = BigDecimal.ONE.subtract(salePrice.divide(basePrice, 4, BigDecimal.ROUND_HALF_UP));
            this.discountPercentage = discount.multiply(new BigDecimal("100")).setScale(2, BigDecimal.ROUND_HALF_UP);
        }
    }
    
    /**
     * Sets the discount percentage and automatically calculates the sale price.
     * 
     * @param discountPercentage The discount percentage to set
     */
    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
        
        if (basePrice != null && discountPercentage != null) {
            BigDecimal discountFactor = BigDecimal.ONE.subtract(discountPercentage.divide(new BigDecimal("100"), 4, BigDecimal.ROUND_HALF_UP));
            this.salePrice = basePrice.multiply(discountFactor).setScale(2, BigDecimal.ROUND_HALF_UP);
        }
    }

    /**
     * Creates a builder for Price
     * 
     * @return a new Price.PriceBuilder
     */
    public static PriceBuilder builder() {
        return new PriceBuilder();
    }
    
    /**
     * Builder class for Price
     */
    public static class PriceBuilder {
        private final Price price = new Price();
        
        public PriceBuilder product(Product product) {
            price.setProduct(product);
            return this;
        }
        
        public PriceBuilder basePrice(BigDecimal basePrice) {
            price.setBasePrice(basePrice);
            return this;
        }
        
        public PriceBuilder salePrice(BigDecimal salePrice) {
            price.setSalePrice(salePrice);
            return this;
        }
        
        public PriceBuilder currency(String currency) {
            price.setCurrency(currency);
            return this;
        }
        
        public PriceBuilder discountPercentage(BigDecimal discountPercentage) {
            price.setDiscountPercentage(discountPercentage);
            return this;
        }
        
        public PriceBuilder effectiveDate(LocalDateTime effectiveDate) {
            price.setEffectiveDate(effectiveDate);
            return this;
        }
        
        public PriceBuilder expiryDate(LocalDateTime expiryDate) {
            price.setExpiryDate(expiryDate);
            return this;
        }
        
        public Price build() {
            // TODO: Add validation logic before returning the built object
            return price;
        }
    }
}