package com.gradlemedium204.notification.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration class for notification retry policies including backoff strategies and limits.
 * This class manages retry behavior for failed notification deliveries using exponential backoff
 * with jitter to prevent thundering herd issues during retry storms.
 * 
 * @version 1.0
 */
@Configuration
@Component
@ConfigurationProperties(prefix = "notification.retry")
public class RetryConfiguration {

    /**
     * Maximum number of retry attempts before giving up on notification delivery.
     * Default value is 3, configurable via application properties.
     */
    private int maxRetryAttempts = 3;
    
    /**
     * Base delay in milliseconds for retry calculations
     */
    private long baseDelayMs = 1000;
    
    /**
     * Maximum delay in milliseconds to cap exponential growth
     */
    private long maxDelayMs = 60000; // 1 minute
    
    /**
     * Jitter factor to add randomness to delay calculations (0-1)
     */
    private double jitterFactor = 0.25;

    /**
     * Calculate delay for specific retry attempt using exponential backoff with jitter.
     * The formula used is: min(maxDelay, baseDelay * (2^attemptNumber)) * (1 ± random jitter)
     *
     * @param attemptNumber The current retry attempt number (1-based)
     * @return The calculated delay in milliseconds before the next retry
     */
    public long calculateDelay(int attemptNumber) {
        if (attemptNumber <= 0) {
            // FIXME: Should we throw an exception for invalid attempt numbers?
            return 0;
        }
        
        // Calculate exponential backoff: baseDelay * 2^(attemptNumber-1)
        // We use attemptNumber-1 because first attempt would be 2^0 = 1
        double exponentialDelay = baseDelayMs * Math.pow(2, attemptNumber - 1);
        
        // Cap at maximum delay
        long calculatedDelay = (long) Math.min(exponentialDelay, maxDelayMs);
        
        // Apply jitter to prevent thundering herd problem
        // TODO: Consider making jitter configurable through properties file
        double jitter = 1.0 + (Math.random() * jitterFactor * 2 - jitterFactor);
        long finalDelay = (long) (calculatedDelay * jitter);
        
        return finalDelay;
    }

    /**
     * Get the maximum number of retry attempts
     * 
     * @return the maxRetryAttempts
     */
    public int getMaxRetryAttempts() {
        return maxRetryAttempts;
    }

    /**
     * Set the maximum number of retry attempts
     * 
     * @param maxRetryAttempts the maxRetryAttempts to set
     */
    public void setMaxRetryAttempts(int maxRetryAttempts) {
        if (maxRetryAttempts < 0) {
            throw new IllegalArgumentException("Max retry attempts cannot be negative");
        }
        this.maxRetryAttempts = maxRetryAttempts;
    }

    /**
     * Get the base delay in milliseconds
     * 
     * @return the baseDelayMs
     */
    public long getBaseDelayMs() {
        return baseDelayMs;
    }

    /**
     * Set the base delay in milliseconds
     * 
     * @param baseDelayMs the baseDelayMs to set
     */
    public void setBaseDelayMs(long baseDelayMs) {
        if (baseDelayMs <= 0) {
            throw new IllegalArgumentException("Base delay must be positive");
        }
        this.baseDelayMs = baseDelayMs;
    }

    /**
     * Get the maximum delay in milliseconds
     * 
     * @return the maxDelayMs
     */
    public long getMaxDelayMs() {
        return maxDelayMs;
    }

    /**
     * Set the maximum delay in milliseconds
     * 
     * @param maxDelayMs the maxDelayMs to set
     */
    public void setMaxDelayMs(long maxDelayMs) {
        if (maxDelayMs <= 0) {
            throw new IllegalArgumentException("Maximum delay must be positive");
        }
        this.maxDelayMs = maxDelayMs;
    }

    /**
     * Get the jitter factor for randomizing delays
     * 
     * @return the jitterFactor
     */
    public double getJitterFactor() {
        return jitterFactor;
    }

    /**
     * Set the jitter factor for randomizing delays
     * 
     * @param jitterFactor the jitterFactor to set (between 0 and 1)
     */
    public void setJitterFactor(double jitterFactor) {
        if (jitterFactor < 0 || jitterFactor > 1) {
            throw new IllegalArgumentException("Jitter factor must be between 0 and 1");
        }
        this.jitterFactor = jitterFactor;
    }
}