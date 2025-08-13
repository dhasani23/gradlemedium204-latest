package com.gradlemedium204.productcatalog.mapper;

import com.gradlemedium204.productcatalog.model.Price;
import com.gradlemedium204.productcatalog.dto.PriceDto;
import com.gradlemedium204.productcatalog.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between Price entity and PriceDto.
 * This class provides utility methods for converting Price entities to DTOs and vice versa,
 * handling the conversion of individual objects as well as collections.
 */
public class PriceMapper {

    /**
     * Converts a Price entity to a PriceDto.
     *
     * @param price The Price entity to convert
     * @return The resulting PriceDto, or null if the input is null
     */
    public PriceDto toDto(Price price) {
        if (price == null) {
            return null;
        }

        PriceDto priceDto = new PriceDto();
        priceDto.setId(price.getId());
        priceDto.setCreatedAt(price.getCreatedAt());
        priceDto.setUpdatedAt(price.getUpdatedAt());
        priceDto.setVersion(price.getVersion());

        // Set price-specific fields
        priceDto.setBasePrice(price.getBasePrice());
        priceDto.setSalePrice(price.getSalePrice());
        priceDto.setCurrency(price.getCurrency());
        priceDto.setDiscountPercentage(price.getDiscountPercentage());
        priceDto.setEffectiveDate(price.getEffectiveDate());
        priceDto.setExpiryDate(price.getExpiryDate());
        
        // Set product ID if product is not null
        if (price.getProduct() != null) {
            priceDto.setProductId(price.getProduct().getId());
        }

        return priceDto;
    }

    /**
     * Converts a PriceDto to a Price entity.
     * Note: This does not set the Product object reference, which must be handled separately.
     *
     * @param priceDto The PriceDto to convert
     * @return The resulting Price entity, or null if the input is null
     */
    public Price toEntity(PriceDto priceDto) {
        if (priceDto == null) {
            return null;
        }

        Price price = new Price();
        updateEntityFromDto(priceDto, price);

        return price;
    }

    /**
     * Updates a Price entity from a PriceDto.
     * This method updates an existing Price entity with the data from a PriceDto.
     * Note: This does not update the Product object reference, which must be handled separately.
     *
     * @param priceDto The source PriceDto
     * @param price The target Price entity to update
     */
    public void updateEntityFromDto(PriceDto priceDto, Price price) {
        if (priceDto == null || price == null) {
            return;
        }

        // Don't set ID if it's a new entity (null ID in DTO)
        if (priceDto.getId() != null) {
            price.setId(priceDto.getId());
        }
        
        // Don't override audit fields if they exist in the entity
        if (price.getCreatedAt() == null) {
            price.setCreatedAt(priceDto.getCreatedAt());
        }
        price.setUpdatedAt(priceDto.getUpdatedAt());
        price.setVersion(priceDto.getVersion());

        // Set price-specific fields
        price.setBasePrice(priceDto.getBasePrice());
        price.setCurrency(priceDto.getCurrency());
        price.setEffectiveDate(priceDto.getEffectiveDate());
        price.setExpiryDate(priceDto.getExpiryDate());
        
        // Handle sale price and discount percentage which have special setters
        // that calculate the other value automatically
        if (priceDto.getSalePrice() != null) {
            price.setSalePrice(priceDto.getSalePrice());
        } else if (priceDto.getDiscountPercentage() != null) {
            price.setDiscountPercentage(priceDto.getDiscountPercentage());
        }
        
        // FIXME: Product reference is not set here as it requires ProductRepository lookup
        // This should be handled by the service layer
    }

    /**
     * Converts a list of Price entities to a list of PriceDtos.
     *
     * @param prices The list of Price entities to convert
     * @return The resulting list of PriceDtos, or an empty list if the input is null
     */
    public List<PriceDto> toDtoList(List<Price> prices) {
        if (prices == null) {
            return new ArrayList<>();
        }

        return prices.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of PriceDtos to a list of Price entities.
     * Note: Product references are not set, as they require service layer intervention.
     *
     * @param priceDtos The list of PriceDtos to convert
     * @return The resulting list of Price entities, or an empty list if the input is null
     */
    public List<Price> toEntityList(List<PriceDto> priceDtos) {
        if (priceDtos == null) {
            return new ArrayList<>();
        }

        return priceDtos.stream()
                .map(this::toEntity)
                .collect(Collectors.toList());
    }

    /**
     * Creates a Price entity with a Product reference set.
     * This is a convenience method for creating a new Price entity with its Product already set.
     *
     * @param priceDto The PriceDto to convert
     * @param product The Product entity to associate with the Price
     * @return The resulting Price entity with Product set
     */
    public Price toEntityWithProduct(PriceDto priceDto, Product product) {
        Price price = toEntity(priceDto);
        if (price != null) {
            price.setProduct(product);
        }
        return price;
    }

    /**
     * Updates an existing Price entity with data from a PriceDto and sets its Product.
     *
     * @param priceDto The source PriceDto
     * @param price The target Price entity to update
     * @param product The Product entity to associate with the Price
     */
    public void updateEntityFromDtoWithProduct(PriceDto priceDto, Price price, Product product) {
        updateEntityFromDto(priceDto, price);
        if (price != null && product != null) {
            price.setProduct(product);
        }
    }
}