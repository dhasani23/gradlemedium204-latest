package com.gradlemedium204.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.text.SimpleDateFormat;

/**
 * Configuration class for Jackson ObjectMapper customization.
 * Configures JSON serialization/deserialization settings for the application.
 */
@Configuration
public class JacksonConfig {

    private static final String DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";

    /**
     * Creates and configures the primary ObjectMapper bean used throughout the application.
     * This ensures consistent JSON handling across all components.
     *
     * @return configured ObjectMapper instance
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        configureObjectMapper(objectMapper);
        return objectMapper;
    }

    /**
     * Applies application-specific configuration settings to an ObjectMapper instance.
     * Extracted as a separate method to allow reuse for other ObjectMapper instances if needed.
     *
     * @param mapper the ObjectMapper to configure
     */
    public void configureObjectMapper(ObjectMapper mapper) {
        // Date/time handling
        mapper.registerModule(new JavaTimeModule());
        mapper.setDateFormat(new SimpleDateFormat(DATE_FORMAT));
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // Serialization settings
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        
        // Deserialization settings
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
        
        // Pretty printing for development environments
        // TODO: Conditionally enable this based on environment (dev vs prod)
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        
        // FIXME: Add custom serializers/deserializers for complex domain objects
        
        // Configure further customizations as needed
        configureProblemHandling(mapper);
    }
    
    /**
     * Configures problem handling specifics for the ObjectMapper.
     * This includes handling of certain edge cases and validation issues.
     *
     * @param mapper the ObjectMapper to configure
     */
    private void configureProblemHandling(ObjectMapper mapper) {
        // Enable strict duplicate detection
        mapper.enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY);
        
        // Configure numeric handling
        mapper.enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        
        // Handling of empty values
        // Using WRITE_EMPTY_JSON_ARRAYS is deprecated, we'll just leave it at the default behavior
        // as modern Jackson handles empty arrays well by default
        
        // TODO: Register custom modules for application-specific serialization
    }
}