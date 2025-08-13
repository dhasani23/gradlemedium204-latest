package com.gradlemedium204.awsintegration.pool;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sqs.AmazonSQS;
import com.gradlemedium204.awsintegration.factory.AwsClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Connection pool management for AWS service connections and resources.
 * Maintains a pool of AWS client instances by region to avoid creating new
 * connections for each request. This improves performance and reduces
 * connection overhead when working with AWS services across multiple regions.
 *
 * The pool manages connections for:
 * - Amazon SNS (Simple Notification Service)
 * - Amazon SQS (Simple Queue Service)
 * - Amazon DynamoDB
 *
 * @since 1.0.0
 */
public class AwsConnectionPool {

    private static final Logger LOGGER = LoggerFactory.getLogger(AwsConnectionPool.class);

    /**
     * Factory for creating AWS clients
     */
    private final AwsClientFactory clientFactory;

    /**
     * Pool of SNS clients mapped by region
     */
    private final Map<String, AmazonSNS> snsClients;

    /**
     * Pool of SQS clients mapped by region
     */
    private final Map<String, AmazonSQS> sqsClients;

    /**
     * Pool of DynamoDB clients mapped by region
     */
    private final Map<String, AmazonDynamoDB> dynamoDbClients;

    /**
     * Constructs a new AWS connection pool with the provided client factory.
     *
     * @param clientFactory Factory for creating AWS service clients
     */
    public AwsConnectionPool(AwsClientFactory clientFactory) {
        this.clientFactory = clientFactory;
        this.snsClients = new ConcurrentHashMap<>();
        this.sqsClients = new ConcurrentHashMap<>();
        this.dynamoDbClients = new ConcurrentHashMap<>();
        
        LOGGER.info("Initialized AWS connection pool");
    }

    /**
     * Gets an SNS client for the specified region. If a client for the region
     * already exists in the pool, it returns the existing client. Otherwise,
     * it creates a new client, adds it to the pool, and returns it.
     *
     * @param region AWS region for the SNS client
     * @return AmazonSNS client for the specified region
     */
    public synchronized AmazonSNS getSnsClient(String region) {
        if (region == null || region.isEmpty()) {
            throw new IllegalArgumentException("Region cannot be null or empty");
        }

        // Return existing client if available
        if (snsClients.containsKey(region)) {
            LOGGER.debug("Retrieved existing SNS client for region: {}", region);
            return snsClients.get(region);
        }

        // Create new client if not in pool
        LOGGER.info("Creating new SNS client for region: {}", region);
        AmazonSNS client = clientFactory.createSnsClient();
        snsClients.put(region, client);
        return client;
    }

    /**
     * Gets an SQS client for the specified region. If a client for the region
     * already exists in the pool, it returns the existing client. Otherwise,
     * it creates a new client, adds it to the pool, and returns it.
     *
     * @param region AWS region for the SQS client
     * @return AmazonSQS client for the specified region
     */
    public synchronized AmazonSQS getSqsClient(String region) {
        if (region == null || region.isEmpty()) {
            throw new IllegalArgumentException("Region cannot be null or empty");
        }

        // Return existing client if available
        if (sqsClients.containsKey(region)) {
            LOGGER.debug("Retrieved existing SQS client for region: {}", region);
            return sqsClients.get(region);
        }

        // Create new client if not in pool
        LOGGER.info("Creating new SQS client for region: {}", region);
        AmazonSQS client = clientFactory.createSqsClient();
        sqsClients.put(region, client);
        return client;
    }

    /**
     * Gets a DynamoDB client for the specified region. If a client for the region
     * already exists in the pool, it returns the existing client. Otherwise,
     * it creates a new client, adds it to the pool, and returns it.
     *
     * @param region AWS region for the DynamoDB client
     * @return AmazonDynamoDB client for the specified region
     */
    public synchronized AmazonDynamoDB getDynamoDbClient(String region) {
        if (region == null || region.isEmpty()) {
            throw new IllegalArgumentException("Region cannot be null or empty");
        }

        // Return existing client if available
        if (dynamoDbClients.containsKey(region)) {
            LOGGER.debug("Retrieved existing DynamoDB client for region: {}", region);
            return dynamoDbClients.get(region);
        }

        // Create new client if not in pool
        LOGGER.info("Creating new DynamoDB client for region: {}", region);
        AmazonDynamoDB client = clientFactory.createDynamoDbClient();
        dynamoDbClients.put(region, client);
        return client;
    }

    /**
     * Closes all pooled connections to AWS services.
     * This method should be called during application shutdown to properly release resources.
     */
    public void closeAll() {
        // Close all SNS clients
        for (Map.Entry<String, AmazonSNS> entry : snsClients.entrySet()) {
            try {
                LOGGER.debug("Shutting down SNS client for region: {}", entry.getKey());
                entry.getValue().shutdown();
            } catch (Exception e) {
                // Log but continue closing other clients
                LOGGER.warn("Error closing SNS client for region {}: {}", entry.getKey(), e.getMessage(), e);
            }
        }
        snsClients.clear();

        // Close all SQS clients
        for (Map.Entry<String, AmazonSQS> entry : sqsClients.entrySet()) {
            try {
                LOGGER.debug("Shutting down SQS client for region: {}", entry.getKey());
                entry.getValue().shutdown();
            } catch (Exception e) {
                // Log but continue closing other clients
                LOGGER.warn("Error closing SQS client for region {}: {}", entry.getKey(), e.getMessage(), e);
            }
        }
        sqsClients.clear();

        // Close all DynamoDB clients
        for (Map.Entry<String, AmazonDynamoDB> entry : dynamoDbClients.entrySet()) {
            try {
                LOGGER.debug("Shutting down DynamoDB client for region: {}", entry.getKey());
                entry.getValue().shutdown();
            } catch (Exception e) {
                // Log but continue closing other clients
                LOGGER.warn("Error closing DynamoDB client for region {}: {}", entry.getKey(), e.getMessage(), e);
            }
        }
        dynamoDbClients.clear();

        LOGGER.info("All AWS connections closed");
    }
    
    // TODO: Add connection health check method to verify connections are still valid
    
    // FIXME: Consider implementing connection timeout and refresh mechanism for long-lived connections
}