package com.gradlemedium204.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Utility class providing structured logging methods for consistent logging across the application.
 * Includes functionality for method entry/exit logging, performance tracking, and audit logging.
 *
 * @author gradlemedium204
 */
public final class LoggingUtil {

    private static final String METHOD_ENTRY_FORMAT = "ENTER: {}({})";
    private static final String METHOD_EXIT_FORMAT = "EXIT: {}; Result: {}";
    private static final String PERFORMANCE_FORMAT = "PERFORMANCE: {} completed in {} ms";
    private static final String AUDIT_FORMAT = "AUDIT: User [{}] performed [{}] on resource [{}]";
    
    private LoggingUtil() {
        // Private constructor to prevent instantiation
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }
    
    /**
     * Logs method entry with parameter values for debugging and tracing purposes.
     * 
     * @param logger The SLF4J logger instance
     * @param methodName The name of the method being entered
     * @param args The method arguments (can be empty)
     */
    public static void logMethodEntry(Logger logger, String methodName, Object... args) {
        if (logger.isDebugEnabled()) {
            String arguments = formatArguments(args);
            logger.debug(METHOD_ENTRY_FORMAT, methodName, arguments);
        }
    }
    
    /**
     * Logs method exit with return value for debugging and tracing purposes.
     * 
     * @param logger The SLF4J logger instance
     * @param methodName The name of the method being exited
     * @param result The method's return value (can be null)
     */
    public static void logMethodExit(Logger logger, String methodName, Object result) {
        if (logger.isDebugEnabled()) {
            String resultStr = (result == null) ? "null" : result.toString();
            // Truncate very large result strings to avoid excessive logging
            if (resultStr.length() > 1000) {
                resultStr = resultStr.substring(0, 997) + "...";
            }
            logger.debug(METHOD_EXIT_FORMAT, methodName, resultStr);
        }
    }
    
    /**
     * Logs performance metrics for operations to help identify performance bottlenecks.
     * 
     * @param logger The SLF4J logger instance
     * @param operation The name of the operation being measured
     * @param durationMs The duration of the operation in milliseconds
     */
    public static void logPerformance(Logger logger, String operation, long durationMs) {
        // Log at different levels based on duration thresholds
        if (durationMs > 5000) {
            logger.warn(PERFORMANCE_FORMAT, operation, durationMs);
        } else if (durationMs > 1000) {
            logger.info(PERFORMANCE_FORMAT, operation, durationMs);
        } else if (logger.isDebugEnabled()) {
            logger.debug(PERFORMANCE_FORMAT, operation, durationMs);
        }
    }
    
    /**
     * Logs audit information for user actions to maintain a record of important system activities.
     * 
     * @param logger The SLF4J logger instance
     * @param userId The identifier of the user performing the action
     * @param action The action being performed (e.g., "CREATE", "UPDATE", "DELETE")
     * @param resource The resource on which the action is performed
     */
    public static void logAudit(Logger logger, String userId, String action, String resource) {
        // Audit logs are important for security and compliance, always log at INFO level
        logger.info(AUDIT_FORMAT, userId, action, resource);
    }
    
    /**
     * Helper method to format method arguments as a string.
     * 
     * @param args The method arguments to format
     * @return A comma-separated string of argument values
     */
    private static String formatArguments(Object... args) {
        if (args == null || args.length == 0) {
            return "";
        }
        
        return Arrays.stream(args)
                .map(arg -> arg == null ? "null" : arg.toString())
                .collect(Collectors.joining(", "));
    }
    
    /**
     * Creates a performance tracker that can be used to measure and log the duration of an operation.
     * 
     * @param logger The SLF4J logger instance
     * @param operation The name of the operation being tracked
     * @return A runnable that, when executed, will log the performance metrics
     */
    public static Runnable createPerformanceTracker(Logger logger, String operation) {
        long startTime = System.currentTimeMillis();
        return () -> {
            long duration = System.currentTimeMillis() - startTime;
            logPerformance(logger, operation, duration);
        };
    }
    
    /**
     * Creates and returns a named logger instance for the specified class.
     * 
     * @param clazz The class for which to create the logger
     * @return A configured SLF4J Logger instance
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }
    
    // TODO: Add support for structured logging with MDC (Mapped Diagnostic Context)
    // FIXME: Performance logging threshold values should be configurable
}