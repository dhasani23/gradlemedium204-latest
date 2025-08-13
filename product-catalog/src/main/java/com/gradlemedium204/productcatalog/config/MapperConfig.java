package com.gradlemedium204.productcatalog.config;

import com.gradlemedium204.productcatalog.mapper.InventoryMapper;
import com.gradlemedium204.productcatalog.mapper.ProductImageMapper;
import com.gradlemedium204.productcatalog.mapper.ProductMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for creating and providing mapper beans.
 * This ensures that all mapper instances are properly managed as Spring beans.
 */
@Configuration
public class MapperConfig {

    /**
     * Create a ProductMapper bean
     *
     * @return Configured ProductMapper instance
     */
    @Bean
    public ProductMapper productMapper() {
        return new ProductMapper();
    }

    /**
     * Create an InventoryMapper bean
     *
     * @return Configured InventoryMapper instance
     */
    @Bean
    public InventoryMapper inventoryMapper() {
        return new InventoryMapper();
    }

    /**
     * Create a ProductImageMapper bean
     *
     * @return Configured ProductImageMapper instance
     */
    @Bean
    public ProductImageMapper productImageMapper() {
        return new ProductImageMapper();
    }
}