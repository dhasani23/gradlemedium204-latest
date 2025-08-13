package com.gradlemedium204.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import lombok.Data;

/**
 * Configuration properties class for common module settings and feature toggles.
 * 
 * This class centralizes all configurable properties used across the common module
 * and provides type-safe access to these properties through Spring's configuration
 * mechanism. Properties are typically configured in application.yml or application.properties.
 * 
 * Example configuration in application.yml:
 * 
 * ```yaml
 * common:
 *   enableAuditLogging: true
 *   enablePerformanceLogging: false
 *   defaultPageSize: 20
 *   maxPageSize: 100
 *   cachePrefix: "app-cache"
 * ```
 */
@Data
@ConfigurationProperties(prefix = "common")
public class CommonProperties {
    
    /**
     * Feature toggle for audit logging.
     * When enabled, the system will log audit events for tracking user actions and changes.
     */
    private boolean enableAuditLogging = false;
    
    /**
     * Feature toggle for performance logging.
     * When enabled, the system will log performance metrics for monitoring and optimization.
     */
    private boolean enablePerformanceLogging = false;
    
    /**
     * Default page size for pagination.
     * Used when no specific page size is provided in pagination requests.
     */
    private int defaultPageSize = 10;
    
    /**
     * Maximum allowed page size.
     * Used to prevent excessive data loading that could impact performance.
     * 
     * TODO: Consider making this configurable per API endpoint based on resource size.
     */
    private int maxPageSize = 50;
    
    /**
     * Prefix for cache keys.
     * Used to namespace cache entries and prevent collisions with other applications.
     * 
     * FIXME: Current implementation may cause cache key collisions in clustered environments.
     * Should incorporate instance ID or other unique identifier.
     */
    private String cachePrefix = "gradlemedium204";
    
    /**
     * Checks if audit logging is enabled.
     * 
     * @return true if audit logging is enabled, false otherwise
     */
    public boolean isAuditLoggingEnabled() {
        return enableAuditLogging;
    }
    
    /**
     * Checks if performance logging is enabled.
     * 
     * @return true if performance logging is enabled, false otherwise
     */
    public boolean isPerformanceLoggingEnabled() {
        return enablePerformanceLogging;
    }
}