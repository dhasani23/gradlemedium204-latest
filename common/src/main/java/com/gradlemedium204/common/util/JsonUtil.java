package com.gradlemedium204.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Utility class for JSON serialization and deserialization operations
 * using Jackson ObjectMapper.
 */
public class JsonUtil {

    /**
     * Static ObjectMapper instance for all JSON operations.
     * Using a single instance is recommended for better performance.
     */
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private JsonUtil() {
        throw new IllegalStateException("Utility class - do not instantiate");
    }

    /**
     * Converts an object to its JSON string representation.
     *
     * @param object the object to convert to JSON
     * @return JSON string representation of the object
     * @throws RuntimeException if serialization fails
     */
    public static String toJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            // FIXME: Consider more specific error handling based on failure type
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }

    /**
     * Converts a JSON string to an object of the specified class.
     *
     * @param <T>   the generic type parameter
     * @param json  the JSON string to convert
     * @param clazz the class type to convert to
     * @return an instance of T with values from the JSON string
     * @throws RuntimeException if deserialization fails
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (IOException e) {
            // TODO: Add logging of the specific error before re-throwing
            throw new RuntimeException("Failed to convert JSON to object", e);
        }
    }

    /**
     * Converts a JSON string to a List of objects of the specified class.
     *
     * @param <T>   the generic type parameter
     * @param json  the JSON string representing an array of objects
     * @param clazz the class type of list elements
     * @return a List of objects of type T
     * @throws RuntimeException if deserialization fails
     */
    public static <T> List<T> fromJsonList(String json, Class<T> clazz) {
        try {
            // Using TypeReference to handle generic collections
            return objectMapper.readValue(json, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (IOException e) {
            // TODO: Consider returning empty list instead of throwing exception in some cases
            return Collections.emptyList();
        }
    }

    /**
     * Validates if a string is valid JSON format.
     *
     * @param json the JSON string to validate
     * @return true if the string is valid JSON, false otherwise
     */
    public static boolean isValidJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Try to parse as a tree to validate the JSON structure
            objectMapper.readTree(json);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Gets the ObjectMapper instance used by this utility.
     * This can be useful when more advanced Jackson operations are needed.
     *
     * @return the ObjectMapper instance
     */
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}