package com.gradlemedium204.awsintegration.service;

import com.gradlemedium204.awsintegration.model.DynamoDbItem;

import java.util.List;

/**
 * Interface defining contract for NoSQL database operations.
 * 
 * This interface provides abstractions for interacting with DynamoDB or other NoSQL databases.
 * Implementations should handle the specific AWS SDK interactions and error handling.
 * 
 * @author gradlemedium204
 * @version 1.0
 */
public interface NoSqlDatabase {
    
    /**
     * Put an item into the database.
     * 
     * @param item The item to be stored in DynamoDB
     * @throws com.gradlemedium204.awsintegration.exception.DynamoDbException if database operation fails
     */
    void putItem(DynamoDbItem item);
    
    /**
     * Get an item from the database using partition and sort key.
     * 
     * @param tableName Name of the DynamoDB table
     * @param partitionKey Partition key value to identify the item
     * @param sortKey Sort key value to identify the item (can be null for tables with only partition key)
     * @return The retrieved DynamoDbItem or null if not found
     * @throws com.gradlemedium204.awsintegration.exception.DynamoDbException if database operation fails
     */
    DynamoDbItem getItem(String tableName, String partitionKey, String sortKey);
    
    /**
     * Update an existing item in the database.
     * If the item doesn't exist, behavior depends on implementation (may create new item or throw exception).
     * 
     * @param item The item with updated attributes to be saved in the database
     * @throws com.gradlemedium204.awsintegration.exception.DynamoDbException if database operation fails
     */
    void updateItem(DynamoDbItem item);
    
    /**
     * Delete an item from the database using partition and sort key.
     * 
     * @param tableName Name of the DynamoDB table
     * @param partitionKey Partition key value to identify the item
     * @param sortKey Sort key value to identify the item (can be null for tables with only partition key)
     * @throws com.gradlemedium204.awsintegration.exception.DynamoDbException if database operation fails
     */
    void deleteItem(String tableName, String partitionKey, String sortKey);
    
    /**
     * Query items by partition key.
     * 
     * @param tableName Name of the DynamoDB table
     * @param partitionKey Partition key value to query items
     * @return List of DynamoDbItems matching the partition key (empty list if none found)
     * @throws com.gradlemedium204.awsintegration.exception.DynamoDbException if database operation fails
     */
    List<DynamoDbItem> query(String tableName, String partitionKey);
    
    // TODO: Add pagination support for query operations
    
    // TODO: Add support for secondary indexes queries
    
    // FIXME: Consider adding batch operations for better performance
}