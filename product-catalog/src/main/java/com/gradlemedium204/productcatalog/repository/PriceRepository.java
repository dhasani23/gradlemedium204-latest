package com.gradlemedium204.productcatalog.repository;

import com.gradlemedium204.productcatalog.model.Price;
import com.gradlemedium204.productcatalog.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JPA repository for price data access operations.
 * This repository provides methods for querying price information with various criteria.
 */
@Repository
public interface PriceRepository extends JpaRepository<Price, Long> {

    /**
     * Find all prices for a specific product
     *
     * @param product the product to find prices for
     * @return a list of prices for the given product
     */
    List<Price> findByProduct(Product product);

    /**
     * Find the current active price for a specific product.
     * Returns the price that is currently effective based on effective and expiry dates.
     *
     * @param product the product to find the current price for
     * @return an Optional containing the current price if found, empty otherwise
     */
    @Query("SELECT p FROM Price p WHERE p.product = :product " +
           "AND (p.effectiveDate IS NULL OR p.effectiveDate <= CURRENT_TIMESTAMP) " +
           "AND (p.expiryDate IS NULL OR p.expiryDate > CURRENT_TIMESTAMP) " +
           "ORDER BY p.effectiveDate DESC")
    Optional<Price> findCurrentPriceByProduct(@Param("product") Product product);

    /**
     * Find prices by currency code
     *
     * @param currency the currency code (e.g. USD, EUR, GBP)
     * @return a list of prices in the specified currency
     */
    List<Price> findByCurrency(String currency);

    /**
     * Find products that are currently on sale.
     * Sale prices are identified by having a non-null sale price that is less than the base price,
     * and the price is currently active based on effective and expiry dates.
     *
     * @return a list of prices for products on sale
     */
    @Query("SELECT p FROM Price p WHERE p.salePrice IS NOT NULL " +
           "AND p.salePrice < p.basePrice " +
           "AND (p.effectiveDate IS NULL OR p.effectiveDate <= CURRENT_TIMESTAMP) " +
           "AND (p.expiryDate IS NULL OR p.expiryDate > CURRENT_TIMESTAMP)")
    List<Price> findSalePrices();

    /**
     * Find prices that will expire within a specified number of days
     * 
     * @param days the number of days from now
     * @return a list of prices expiring within the specified days
     */
    @Query("SELECT p FROM Price p WHERE p.expiryDate BETWEEN CURRENT_TIMESTAMP AND :endDate")
    List<Price> findPricesExpiringWithinDays(@Param("endDate") LocalDateTime endDate);

    /**
     * Find prices with discounts greater than or equal to the specified percentage
     * 
     * @param discountPercentage the minimum discount percentage to search for
     * @return a list of prices with discounts greater than or equal to the specified percentage
     */
    List<Price> findByDiscountPercentageGreaterThanEqual(double discountPercentage);
    
    /**
     * Find prices for a specific product and currency
     *
     * @param product the product to find prices for
     * @param currency the currency code
     * @return a list of prices for the given product and currency
     */
    List<Price> findByProductAndCurrency(Product product, String currency);
    
    /**
     * Check if a product has any active sale prices
     * 
     * @param product the product to check for sales
     * @return true if the product has any active sale price, false otherwise
     */
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Price p " +
           "WHERE p.product = :product " +
           "AND p.salePrice IS NOT NULL " +
           "AND p.salePrice < p.basePrice " +
           "AND (p.effectiveDate IS NULL OR p.effectiveDate <= CURRENT_TIMESTAMP) " +
           "AND (p.expiryDate IS NULL OR p.expiryDate > CURRENT_TIMESTAMP)")
    boolean hasActiveSalePrice(@Param("product") Product product);
    
    // TODO: Add methods to find prices in a specific date range
    
    // FIXME: The discount calculation might need to be standardized between database queries and the entity class
}