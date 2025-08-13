package com.gradlemedium204.common.util;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Utility class providing helper methods for collection manipulation including
 * null-safe operations, filtering, and transformations.
 * 
 * This utility class helps avoid common boilerplate code when dealing with collections
 * and handles null-safety concerns in a centralized way.
 */
public final class CollectionUtil {

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private CollectionUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Checks if a collection is null or empty.
     * 
     * @param collection The collection to check
     * @return true if the collection is null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * Checks if a collection is not null and not empty.
     * 
     * @param collection The collection to check
     * @return true if the collection is not null and contains at least one element,
     *         false otherwise
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isNullOrEmpty(collection);
    }

    /**
     * Safely returns the size of a collection, handling null collections.
     * 
     * @param collection The collection to get the size of
     * @return The size of the collection, or 0 if the collection is null
     */
    public static int safeSize(Collection<?> collection) {
        return collection == null ? 0 : collection.size();
    }

    /**
     * Returns the first element of a list wrapped in an Optional.
     * 
     * @param <T> The type of elements in the list
     * @param list The list to get the first element from
     * @return An Optional containing the first element, or an empty Optional if the list is null or empty
     */
    public static <T> Optional<T> getFirst(List<T> list) {
        if (isNullOrEmpty(list)) {
            return Optional.empty();
        }
        
        return Optional.ofNullable(list.get(0));
    }

    /**
     * Returns the last element of a list wrapped in an Optional.
     * 
     * @param <T> The type of elements in the list
     * @param list The list to get the last element from
     * @return An Optional containing the last element, or an empty Optional if the list is null or empty
     */
    public static <T> Optional<T> getLast(List<T> list) {
        if (isNullOrEmpty(list)) {
            return Optional.empty();
        }
        
        return Optional.ofNullable(list.get(list.size() - 1));
    }
    
    // TODO: Add additional collection transformation methods like filter, map, etc.
    
    // FIXME: Consider performance implications for large collections
}