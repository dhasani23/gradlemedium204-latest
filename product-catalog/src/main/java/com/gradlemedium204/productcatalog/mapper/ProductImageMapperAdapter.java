package com.gradlemedium204.productcatalog.mapper;

import com.gradlemedium204.productcatalog.dto.ProductImageDto;
import com.gradlemedium204.productcatalog.model.ProductImage;
import org.springframework.stereotype.Component;

/**
 * Adapter class for ProductImageMapper that explicitly handles the conversion
 * between ProductImage entities and ProductImageDto objects.
 */
@Component
public class ProductImageMapperAdapter {

    private final ProductImageMapper mapper;

    /**
     * Constructor with required dependencies
     *
     * @param mapper The ProductImageMapper to use for conversions
     */
    public ProductImageMapperAdapter(ProductImageMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Convert a ProductImage entity to a ProductImageDto
     *
     * @param entity The ProductImage entity to convert
     * @return The converted ProductImageDto
     */
    public ProductImageDto convertToDto(ProductImage entity) {
        return mapper.toDto(entity);
    }

    /**
     * Convert a ProductImageDto to a ProductImage entity
     *
     * @param dto The ProductImageDto to convert
     * @return The converted ProductImage entity
     */
    public ProductImage convertToEntity(ProductImageDto dto) {
        return mapper.toEntity(dto);
    }
}