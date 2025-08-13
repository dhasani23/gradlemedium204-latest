package com.gradlemedium204.awsintegration.retry;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Configuration class defining retry policies for AWS operations.
 * This class provides functionality to determine when AWS operations should be retried
 * after failures based on exception types and attempt counts.
 *
 * The retry policy implements exponential backoff with configurable parameters:
 * - Maximum number of retry attempts
 * - Base delay between retries
 * - Exponential backoff multiplier
 */
public class RetryPolicy {
    
    // Default values for retry settings
    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final long DEFAULT_RETRY_DELAY = 1000; // 1 second
    private static final double DEFAULT_BACKOFF_MULTIPLIER = 2.0;
    
    // Set of exception types that are eligible for retry
    private static final Set<Class<? extends Exception>> RETRIABLE_EXCEPTIONS = new HashSet<>(Arrays.asList(
        java.net.SocketTimeoutException.class,
        java.net.ConnectException.class,
        java.io.IOException.class
    ));
    
    // Fields
    private int maxRetries;
    private long retryDelay;
    private double backoffMultiplier;
    
    /**
     * Default constructor with default retry settings:
     * - maxRetries: 3
     * - retryDelay: 1000 ms (1 second)
     * - backoffMultiplier: 2.0
     */
    public RetryPolicy() {
        this.maxRetries = DEFAULT_MAX_RETRIES;
        this.retryDelay = DEFAULT_RETRY_DELAY;
        this.backoffMultiplier = DEFAULT_BACKOFF_MULTIPLIER;
    }
    
    /**
     * Constructor with custom retry settings.
     * 
     * @param maxRetries The maximum number of retry attempts
     * @param retryDelay The initial delay between retries in milliseconds
     */
    public RetryPolicy(int maxRetries, long retryDelay) {
        this.maxRetries = maxRetries;
        this.retryDelay = retryDelay;
        this.backoffMultiplier = DEFAULT_BACKOFF_MULTIPLIER;
    }
    
    /**
     * Constructor with full custom retry settings.
     * 
     * @param maxRetries The maximum number of retry attempts
     * @param retryDelay The initial delay between retries in milliseconds
     * @param backoffMultiplier Multiplier for exponential backoff calculation
     */
    public RetryPolicy(int maxRetries, long retryDelay, double backoffMultiplier) {
        this.maxRetries = maxRetries;
        this.retryDelay = retryDelay;
        this.backoffMultiplier = backoffMultiplier;
    }
    
    /**
     * Determines whether an operation should be retried based on the exception and attempt number.
     * 
     * @param exception The exception that was thrown during the operation
     * @param attemptNumber The current attempt number (1-based)
     * @return true if the operation should be retried, false otherwise
     */
    public boolean shouldRetry(Exception exception, int attemptNumber) {
        // Check if we've exceeded max retries
        if (attemptNumber > maxRetries) {
            return false;
        }
        
        // Check if the exception is retriable
        for (Class<? extends Exception> retriableClass : RETRIABLE_EXCEPTIONS) {
            if (retriableClass.isInstance(exception)) {
                return true;
            }
        }
        
        // Additional check for AWS-specific exceptions
        // TODO: Add specific AWS service exceptions that should be retried
        if (exception.getMessage() != null && 
            (exception.getMessage().contains("throttling") || 
             exception.getMessage().contains("rate exceeded"))) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Calculates the delay for the current retry attempt using exponential backoff.
     * 
     * @param attemptNumber The current attempt number (1-based)
     * @return The delay in milliseconds to wait before the next retry
     */
    public long getRetryDelayForAttempt(int attemptNumber) {
        // Exponential backoff: delay * (multiplier ^ (attemptNumber - 1))
        return (long)(retryDelay * Math.pow(backoffMultiplier, attemptNumber - 1));
    }
    
    /**
     * Adds an exception type to the set of retriable exceptions.
     * 
     * @param exceptionClass The exception class to add
     */
    public void addRetriableException(Class<? extends Exception> exceptionClass) {
        RETRIABLE_EXCEPTIONS.add(exceptionClass);
    }
    
    // Getters and Setters
    
    public int getMaxRetries() {
        return maxRetries;
    }
    
    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }
    
    public long getRetryDelay() {
        return retryDelay;
    }
    
    public void setRetryDelay(long retryDelay) {
        this.retryDelay = retryDelay;
    }
    
    public double getBackoffMultiplier() {
        return backoffMultiplier;
    }
    
    public void setBackoffMultiplier(double backoffMultiplier) {
        this.backoffMultiplier = backoffMultiplier;
    }
    
    /**
     * FIXME: The static RETRIABLE_EXCEPTIONS set is shared across all instances,
     * which might cause issues if multiple RetryPolicy instances customize it.
     * Consider making this instance-specific in a future update.
     */
}