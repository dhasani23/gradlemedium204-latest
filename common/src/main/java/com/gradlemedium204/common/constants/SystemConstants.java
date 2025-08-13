package com.gradlemedium204.common.constants;

/**
 * System-wide constants including default values, configuration keys, and common strings.
 * These constants are used across the application to maintain consistency and avoid duplication.
 * 
 * @since 1.0
 */
public final class SystemConstants {

    /**
     * Private constructor to prevent instantiation of constants class.
     */
    private SystemConstants() {
        // This constructor is intentionally empty. Nothing special is needed here.
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Default page size for pagination in list operations.
     * This value is used when no specific page size is requested.
     */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /**
     * Maximum allowed page size for pagination.
     * Requests for larger page sizes will be limited to this value to prevent performance issues.
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * Default sort direction for queries.
     * Valid values are "ASC" (ascending) and "DESC" (descending).
     */
    public static final String DEFAULT_SORT_DIRECTION = "ASC";

    /**
     * System user identifier for automated operations.
     * This ID is used when operations are performed by the system rather than a specific user.
     */
    public static final String SYSTEM_USER_ID = "system";

    /**
     * Common prefix for cache keys.
     * All cache keys in the application should use this prefix to avoid conflicts with other applications.
     */
    public static final String CACHE_PREFIX = "gradlemedium204:";

    // TODO: Consider adding environment-specific constants for different deployment environments
    
    // FIXME: Evaluate if these constants should be externalized to configuration properties
    // for easier management across environments
}