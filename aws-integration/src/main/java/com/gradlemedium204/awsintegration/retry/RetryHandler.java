package com.gradlemedium204.awsintegration.retry;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handler class implementing retry logic for failed AWS operations.
 * This class provides methods to execute operations with retry capabilities
 * based on configured retry policies.
 */
public class RetryHandler {
    private static final Logger LOGGER = Logger.getLogger(RetryHandler.class.getName());
    
    // The executor for async operations
    private final Executor asyncExecutor;
    
    // The retry policy configuration
    private final RetryPolicy retryPolicy;
    
    /**
     * Constructor with a specified retry policy.
     *
     * @param retryPolicy The retry policy configuration to use
     */
    public RetryHandler(RetryPolicy retryPolicy) {
        this.retryPolicy = retryPolicy;
        this.asyncExecutor = Executors.newCachedThreadPool();
    }
    
    /**
     * Constructor with a specified retry policy and executor.
     *
     * @param retryPolicy The retry policy configuration to use
     * @param executor The executor to use for async operations
     */
    public RetryHandler(RetryPolicy retryPolicy, Executor executor) {
        this.retryPolicy = retryPolicy;
        this.asyncExecutor = executor;
    }
    
    /**
     * Execute an operation with retry logic.
     * If the operation fails with a retriable exception, it will be retried
     * according to the configured retry policy.
     *
     * @param <T> The return type of the operation
     * @param operation The operation to execute as a Supplier
     * @return The result of the operation
     * @throws RuntimeException if all retry attempts fail
     */
    public <T> T executeWithRetry(Supplier<T> operation) {
        int attemptNumber = 1;
        Exception lastException = null;
        
        while (true) {
            try {
                return operation.get();
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Attempt {0} failed: {1}", new Object[]{attemptNumber, e.getMessage()});
                lastException = e;
                
                if (!retryPolicy.shouldRetry(e, attemptNumber)) {
                    break;
                }
                
                long delayMs = retryPolicy.getRetryDelayForAttempt(attemptNumber);
                LOGGER.log(Level.INFO, "Retrying in {0}ms (attempt {1}/{2})", 
                        new Object[]{delayMs, attemptNumber, retryPolicy.getMaxRetries()});
                
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted", ie);
                }
                
                attemptNumber++;
            }
        }
        
        // If we get here, all retry attempts have failed
        throw new RuntimeException("All retry attempts failed. Last exception: " + 
                lastException.getMessage(), lastException);
    }
    
    /**
     * Execute an operation asynchronously with retry logic.
     * If the operation fails with a retriable exception, it will be retried
     * according to the configured retry policy.
     *
     * @param <T> The return type of the operation
     * @param operation The operation to execute as a Supplier
     * @return A CompletableFuture that will complete with the operation result
     */
    public <T> CompletableFuture<T> executeWithRetryAsync(Supplier<T> operation) {
        return CompletableFuture.supplyAsync(() -> {
            return executeWithRetry(operation);
        }, asyncExecutor);
    }
    
    /**
     * Internal method to execute retry logic with attempt tracking.
     * This method is used by both synchronous and asynchronous execution paths.
     *
     * @param <T> The return type of the operation
     * @param operation The operation to execute
     * @param attemptNumber The current attempt number (1-based)
     * @return The result of the operation
     * @throws Exception if the operation fails and should not be retried
     */
    private <T> T executeWithRetryInternal(Supplier<T> operation, int attemptNumber) throws Exception {
        try {
            return operation.get();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Attempt {0} failed: {1}", new Object[]{attemptNumber, e.getMessage()});
            
            if (!retryPolicy.shouldRetry(e, attemptNumber) || attemptNumber >= retryPolicy.getMaxRetries()) {
                throw e;
            }
            
            long delayMs = retryPolicy.getRetryDelayForAttempt(attemptNumber);
            LOGGER.log(Level.INFO, "Retrying in {0}ms (attempt {1}/{2})", 
                    new Object[]{delayMs, attemptNumber, retryPolicy.getMaxRetries()});
            
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Retry interrupted", ie);
            }
            
            return executeWithRetryInternal(operation, attemptNumber + 1);
        }
    }
    
    /**
     * Get the retry policy associated with this handler.
     *
     * @return The retry policy
     */
    public RetryPolicy getRetryPolicy() {
        return retryPolicy;
    }
    
    /**
     * TODO: Implement circuit breaker pattern to prevent excessive retries
     * when a service is consistently failing.
     */
    
    /**
     * FIXME: The current implementation does not handle interruptions properly.
     * Need to ensure that interrupted flag is preserved during retries.
     */
}