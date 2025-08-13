package com.gradlemedium204.awsintegration.metrics;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Metrics collection class for AWS service operations and performance monitoring.
 * This class tracks various AWS service operations metrics including:
 * - SNS message publishing count
 * - SQS message processing count
 * - DynamoDB operation count
 * 
 * The metrics are thread-safe using atomic counters and can be used in a multi-threaded
 * environment for monitoring AWS service interaction frequency and performance.
 */
public class AwsMetrics {
    
    // Atomic counters for thread-safe metrics collection
    private final AtomicLong snsMessageCount;
    private final AtomicLong sqsMessageCount;
    private final AtomicLong dynamoDbOperationCount;
    
    /**
     * Constructor initializes all metric counters to zero.
     */
    public AwsMetrics() {
        this.snsMessageCount = new AtomicLong(0);
        this.sqsMessageCount = new AtomicLong(0);
        this.dynamoDbOperationCount = new AtomicLong(0);
    }
    
    /**
     * Increments the counter for SNS messages published.
     * This method should be called each time an SNS message is published.
     */
    public void incrementSnsMessageCount() {
        snsMessageCount.incrementAndGet();
    }
    
    /**
     * Increments the counter for SQS messages processed.
     * This method should be called each time an SQS message is processed.
     */
    public void incrementSqsMessageCount() {
        sqsMessageCount.incrementAndGet();
    }
    
    /**
     * Increments the counter for DynamoDB operations performed.
     * This method should be called each time a DynamoDB operation is executed.
     */
    public void incrementDynamoDbOperationCount() {
        dynamoDbOperationCount.incrementAndGet();
    }
    
    /**
     * Retrieves all metrics as a map of metric names to their current values.
     * 
     * @return A map containing all metrics with their current counts
     */
    public Map<String, Long> getMetrics() {
        Map<String, Long> metrics = new HashMap<>();
        
        metrics.put("sns.messages.count", snsMessageCount.get());
        metrics.put("sqs.messages.count", sqsMessageCount.get());
        metrics.put("dynamodb.operations.count", dynamoDbOperationCount.get());
        
        // TODO: Add more granular metrics for specific operation types
        // FIXME: Consider adding timing metrics for operation performance
        
        return metrics;
    }
    
    /**
     * Gets the current count of SNS messages published.
     * 
     * @return The number of SNS messages published
     */
    public long getSnsMessageCount() {
        return snsMessageCount.get();
    }
    
    /**
     * Gets the current count of SQS messages processed.
     * 
     * @return The number of SQS messages processed
     */
    public long getSqsMessageCount() {
        return sqsMessageCount.get();
    }
    
    /**
     * Gets the current count of DynamoDB operations performed.
     * 
     * @return The number of DynamoDB operations performed
     */
    public long getDynamoDbOperationCount() {
        return dynamoDbOperationCount.get();
    }
}