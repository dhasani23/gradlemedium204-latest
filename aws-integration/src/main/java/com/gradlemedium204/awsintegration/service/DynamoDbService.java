package com.gradlemedium204.awsintegration.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.model.*;
import com.amazonaws.AmazonServiceException;
import com.gradlemedium204.awsintegration.config.AwsProperties;
import com.gradlemedium204.awsintegration.model.DynamoDbItem;
import com.gradlemedium204.awsintegration.exception.DynamoDbException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class for DynamoDB operations including CRUD operations and table management.
 * Implements the NoSqlDatabase interface to provide standardized operations for DynamoDB.
 * 
 * This service handles interactions with AWS DynamoDB and provides error handling and
 * conversion between DynamoDB items and application model objects.
 */
@Service
public class DynamoDbService implements NoSqlDatabase {
    
    private static final Logger logger = LoggerFactory.getLogger(DynamoDbService.class);
    
    private final AmazonDynamoDB dynamoDbClient;
    private final AwsProperties awsProperties;
    
    /**
     * Constructs a DynamoDbService with required AWS client and properties.
     * 
     * @param dynamoDbClient DynamoDB client for AWS operations
     * @param awsProperties AWS configuration properties
     */
    @Autowired
    public DynamoDbService(AmazonDynamoDB dynamoDbClient, AwsProperties awsProperties) {
        this.dynamoDbClient = dynamoDbClient;
        this.awsProperties = awsProperties;
        logger.info("DynamoDbService initialized with endpoint: {}", 
                awsProperties.getDynamoDbEndpoint() != null ? 
                awsProperties.getDynamoDbEndpoint() : "default AWS endpoint");
    }
    
    /**
     * {@inheritDoc}
     * 
     * This implementation converts the DynamoDbItem to AWS SDK's attribute value map
     * and uses PutItemRequest to store the item in DynamoDB.
     */
    @Override
    public void putItem(DynamoDbItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        
        String tableName = item.getTableName();
        if (tableName == null || tableName.isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        
        try {
            Map<String, AttributeValue> attributeMap = convertToAttributeValueMap(item);
            
            // Apply versioning if enabled
            if (item.getVersion() != null) {
                item.incrementVersion();
                attributeMap.put("version", new AttributeValue().withN(item.getVersion().toString()));
            }
            
            PutItemRequest putItemRequest = new PutItemRequest()
                    .withTableName(tableName)
                    .withItem(attributeMap);
            
            dynamoDbClient.putItem(putItemRequest);
            logger.debug("Successfully put item in table: {}, partition key: {}", 
                    tableName, item.getPartitionKey());
            
        } catch (AmazonServiceException e) {
            logger.error("Failed to put item in DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Failed to put item in DynamoDB", e, tableName);
        } catch (Exception e) {
            logger.error("Unexpected error putting item in DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Unexpected error putting item in DynamoDB", e, tableName);
        }
    }
    
    /**
     * {@inheritDoc}
     * 
     * This implementation creates a GetItemRequest with the provided keys and
     * retrieves the item from DynamoDB.
     */
    @Override
    public DynamoDbItem getItem(String tableName, String partitionKey, String sortKey) {
        if (tableName == null || tableName.isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        if (partitionKey == null || partitionKey.isEmpty()) {
            throw new IllegalArgumentException("Partition key cannot be null or empty");
        }
        
        try {
            Map<String, AttributeValue> key = new HashMap<>();
            key.put("id", new AttributeValue().withS(partitionKey)); // Assuming primary key attribute name is "id"
            
            if (sortKey != null && !sortKey.isEmpty()) {
                key.put("sortKey", new AttributeValue().withS(sortKey)); // Assuming sort key attribute name is "sortKey"
            }
            
            GetItemRequest getItemRequest = new GetItemRequest()
                    .withTableName(tableName)
                    .withKey(key);
            
            GetItemResult result = dynamoDbClient.getItem(getItemRequest);
            
            if (result.getItem() == null || result.getItem().isEmpty()) {
                logger.debug("No item found in table: {} with partition key: {} and sort key: {}", 
                        tableName, partitionKey, sortKey);
                return null;
            }
            
            DynamoDbItem item = convertFromAttributeValueMap(result.getItem(), tableName);
            item.setPartitionKey(partitionKey);
            item.setSortKey(sortKey);
            
            return item;
            
        } catch (AmazonServiceException e) {
            logger.error("Failed to get item from DynamoDB table: {}, partition key: {}, error: {}", 
                    tableName, partitionKey, e.getMessage());
            throw new DynamoDbException("Failed to get item from DynamoDB", e, tableName);
        } catch (Exception e) {
            logger.error("Unexpected error getting item from DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Unexpected error getting item from DynamoDB", e, tableName);
        }
    }
    
    /**
     * {@inheritDoc}
     * 
     * This implementation uses UpdateItemRequest to modify an existing item
     * or create a new one if it doesn't exist.
     */
    @Override
    public void updateItem(DynamoDbItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        
        String tableName = item.getTableName();
        if (tableName == null || tableName.isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        
        if (item.getPartitionKey() == null || item.getPartitionKey().isEmpty()) {
            throw new IllegalArgumentException("Partition key cannot be null or empty");
        }
        
        try {
            // Create key for the item
            Map<String, AttributeValue> key = new HashMap<>();
            key.put("id", new AttributeValue().withS(item.getPartitionKey()));
            
            if (item.hasSortKey()) {
                key.put("sortKey", new AttributeValue().withS(item.getSortKey()));
            }
            
            // Prepare expressions for update
            Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
            StringBuilder updateExpression = new StringBuilder("SET ");
            
            int attributeCount = 0;
            for (Map.Entry<String, Object> entry : item.getAttributes().entrySet()) {
                String attributeName = entry.getKey();
                Object value = entry.getValue();
                
                // Skip key attributes which are part of the key map
                if (attributeName.equals("id") || attributeName.equals("sortKey")) {
                    continue;
                }
                
                String placeholder = ":val" + attributeCount;
                AttributeValue attrValue = convertToAttributeValue(value);
                
                if (attributeCount > 0) {
                    updateExpression.append(", ");
                }
                
                updateExpression.append(attributeName).append(" = ").append(placeholder);
                expressionAttributeValues.put(placeholder, attrValue);
                attributeCount++;
            }
            
            // Handle versioning if present
            if (item.getVersion() != null) {
                Long newVersion = item.incrementVersion();
                String versionPlaceholder = ":newVersion";
                String oldVersionPlaceholder = ":oldVersion";
                
                expressionAttributeValues.put(versionPlaceholder, new AttributeValue().withN(newVersion.toString()));
                expressionAttributeValues.put(oldVersionPlaceholder, new AttributeValue().withN(String.valueOf(newVersion - 1)));
                
                if (attributeCount > 0) {
                    updateExpression.append(", ");
                }
                
                updateExpression.append("version = ").append(versionPlaceholder);
                
                // Add condition for optimistic locking
                String conditionExpression = "version = :oldVersion";
                
                UpdateItemRequest updateItemRequest = new UpdateItemRequest()
                        .withTableName(tableName)
                        .withKey(key)
                        .withUpdateExpression(updateExpression.toString())
                        .withExpressionAttributeValues(expressionAttributeValues)
                        .withConditionExpression(conditionExpression);
                
                dynamoDbClient.updateItem(updateItemRequest);
            } else {
                // Simple update without versioning
                UpdateItemRequest updateItemRequest = new UpdateItemRequest()
                        .withTableName(tableName)
                        .withKey(key)
                        .withUpdateExpression(updateExpression.toString())
                        .withExpressionAttributeValues(expressionAttributeValues);
                
                dynamoDbClient.updateItem(updateItemRequest);
            }
            
            logger.debug("Successfully updated item in table: {}, partition key: {}", 
                    tableName, item.getPartitionKey());
            
        } catch (ConditionalCheckFailedException e) {
            logger.error("Optimistic locking failure while updating item in table: {}, partition key: {}", 
                    tableName, item.getPartitionKey());
            throw new DynamoDbException("Optimistic locking failure: item has been modified", tableName);
        } catch (AmazonServiceException e) {
            logger.error("Failed to update item in DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Failed to update item in DynamoDB", e, tableName);
        } catch (Exception e) {
            logger.error("Unexpected error updating item in DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Unexpected error updating item in DynamoDB", e, tableName);
        }
    }
    
    /**
     * {@inheritDoc}
     * 
     * This implementation uses DeleteItemRequest to remove an item from the table.
     */
    @Override
    public void deleteItem(String tableName, String partitionKey, String sortKey) {
        if (tableName == null || tableName.isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        if (partitionKey == null || partitionKey.isEmpty()) {
            throw new IllegalArgumentException("Partition key cannot be null or empty");
        }
        
        try {
            Map<String, AttributeValue> key = new HashMap<>();
            key.put("id", new AttributeValue().withS(partitionKey));
            
            if (sortKey != null && !sortKey.isEmpty()) {
                key.put("sortKey", new AttributeValue().withS(sortKey));
            }
            
            DeleteItemRequest deleteItemRequest = new DeleteItemRequest()
                    .withTableName(tableName)
                    .withKey(key);
            
            dynamoDbClient.deleteItem(deleteItemRequest);
            logger.debug("Successfully deleted item from table: {}, partition key: {}", tableName, partitionKey);
            
        } catch (AmazonServiceException e) {
            logger.error("Failed to delete item from DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Failed to delete item from DynamoDB", e, tableName);
        } catch (Exception e) {
            logger.error("Unexpected error deleting item from DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Unexpected error deleting item from DynamoDB", e, tableName);
        }
    }
    
    /**
     * {@inheritDoc}
     * 
     * This implementation uses QueryRequest to find items by partition key.
     */
    @Override
    public List<DynamoDbItem> query(String tableName, String partitionKey) {
        if (tableName == null || tableName.isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        if (partitionKey == null || partitionKey.isEmpty()) {
            throw new IllegalArgumentException("Partition key cannot be null or empty");
        }
        
        try {
            Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
            expressionAttributeValues.put(":partitionKeyValue", new AttributeValue().withS(partitionKey));
            
            QueryRequest queryRequest = new QueryRequest()
                    .withTableName(tableName)
                    .withKeyConditionExpression("id = :partitionKeyValue") // Assuming primary key attribute name is "id"
                    .withExpressionAttributeValues(expressionAttributeValues);
            
            QueryResult result = dynamoDbClient.query(queryRequest);
            
            List<DynamoDbItem> items = new ArrayList<>();
            for (Map<String, AttributeValue> itemMap : result.getItems()) {
                DynamoDbItem item = convertFromAttributeValueMap(itemMap, tableName);
                items.add(item);
            }
            
            logger.debug("Query returned {} items from table: {}", items.size(), tableName);
            return items;
            
        } catch (AmazonServiceException e) {
            logger.error("Failed to query DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Failed to query DynamoDB table", e, tableName);
        } catch (Exception e) {
            logger.error("Unexpected error querying DynamoDB table: {}, error: {}", tableName, e.getMessage());
            throw new DynamoDbException("Unexpected error querying DynamoDB table", e, tableName);
        }
    }
    
    /**
     * Convert a DynamoDbItem to a map of AttributeValue objects for DynamoDB.
     * 
     * @param item The item to convert
     * @return Map of attribute names to AttributeValue objects
     */
    private Map<String, AttributeValue> convertToAttributeValueMap(DynamoDbItem item) {
        Map<String, AttributeValue> attributeMap = new HashMap<>();
        
        // Add partition key
        attributeMap.put("id", new AttributeValue().withS(item.getPartitionKey()));
        
        // Add sort key if present
        if (item.hasSortKey()) {
            attributeMap.put("sortKey", new AttributeValue().withS(item.getSortKey()));
        }
        
        // Add all other attributes
        for (Map.Entry<String, Object> entry : item.getAttributes().entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            attributeMap.put(key, convertToAttributeValue(value));
        }
        
        return attributeMap;
    }
    
    /**
     * Convert a Java object to an AttributeValue for DynamoDB.
     * 
     * @param value The Java object to convert
     * @return The corresponding AttributeValue
     */
    private AttributeValue convertToAttributeValue(Object value) {
        AttributeValue attributeValue = new AttributeValue();
        
        if (value == null) {
            attributeValue.withNULL(true);
        } else if (value instanceof String) {
            attributeValue.withS((String) value);
        } else if (value instanceof Number) {
            attributeValue.withN(value.toString());
        } else if (value instanceof Boolean) {
            attributeValue.withBOOL((Boolean) value);
        } else if (value instanceof List) {
            // TODO: Implement list conversion
            throw new UnsupportedOperationException("List conversion not yet implemented");
        } else if (value instanceof Map) {
            // TODO: Implement map conversion
            throw new UnsupportedOperationException("Map conversion not yet implemented");
        } else {
            // Default to string representation
            attributeValue.withS(value.toString());
        }
        
        return attributeValue;
    }
    
    /**
     * Convert a map of AttributeValue objects from DynamoDB to a DynamoDbItem.
     * 
     * @param attributeValueMap The map of AttributeValue objects
     * @param tableName The table name to set on the item
     * @return The converted DynamoDbItem
     */
    private DynamoDbItem convertFromAttributeValueMap(Map<String, AttributeValue> attributeValueMap, String tableName) {
        DynamoDbItem item = new DynamoDbItem();
        item.setTableName(tableName);
        
        // Extract partition key (assuming "id" is the partition key name)
        if (attributeValueMap.containsKey("id")) {
            item.setPartitionKey(attributeValueMap.get("id").getS());
        }
        
        // Extract sort key (assuming "sortKey" is the sort key name)
        if (attributeValueMap.containsKey("sortKey")) {
            item.setSortKey(attributeValueMap.get("sortKey").getS());
        }
        
        // Extract version if present
        if (attributeValueMap.containsKey("version")) {
            AttributeValue versionAttr = attributeValueMap.get("version");
            if (versionAttr.getN() != null) {
                item.setVersion(Long.parseLong(versionAttr.getN()));
            }
        }
        
        // Convert all other attributes
        Map<String, Object> attributes = new HashMap<>();
        for (Map.Entry<String, AttributeValue> entry : attributeValueMap.entrySet()) {
            String key = entry.getKey();
            AttributeValue attrValue = entry.getValue();
            
            // Skip keys we've already handled
            if (key.equals("id") || key.equals("sortKey") || key.equals("version")) {
                continue;
            }
            
            Object value = extractValueFromAttribute(attrValue);
            attributes.put(key, value);
        }
        
        item.setAttributes(attributes);
        return item;
    }
    
    /**
     * Extract a Java object from an AttributeValue.
     * 
     * @param attributeValue The AttributeValue to convert
     * @return The corresponding Java object
     */
    private Object extractValueFromAttribute(AttributeValue attributeValue) {
        if (attributeValue.getNULL() != null && attributeValue.getNULL()) {
            return null;
        } else if (attributeValue.getS() != null) {
            return attributeValue.getS();
        } else if (attributeValue.getN() != null) {
            return Double.parseDouble(attributeValue.getN());
        } else if (attributeValue.getBOOL() != null) {
            return attributeValue.getBOOL();
        } else if (attributeValue.getL() != null) {
            // FIXME: Implement proper list conversion
            return attributeValue.getL().toString();
        } else if (attributeValue.getM() != null) {
            // FIXME: Implement proper map conversion
            return attributeValue.getM().toString();
        } else {
            // Default to string representation
            return attributeValue.toString();
        }
    }
    
    // TODO: Add batch operations for better performance (batchGetItem, batchWriteItem)
    
    // TODO: Add support for scan operations with filtering
    
    // TODO: Implement pagination for query and scan results
    
    /**
     * Checks if the DynamoDB service is available by making a simple API call.
     * 
     * @return true if the service is available, false otherwise
     */
    public boolean isAvailable() {
        try {
            // Try to list tables as a simple way to check if DynamoDB is available
            dynamoDbClient.listTables(1); // List just one table to minimize the response size
            return true;
        } catch (Exception e) {
            logger.error("DynamoDB service is not available: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if a specific table can be accessed by attempting to describe it.
     * 
     * @param tableName the name of the table to check
     * @return true if the table can be accessed, false otherwise
     */
    public boolean canAccessTable(String tableName) {
        try {
            if (tableName == null || tableName.isEmpty()) {
                return false;
            }
            
            // Try to describe the table which will throw an exception if
            // the table doesn't exist or we don't have permission to access it
            dynamoDbClient.describeTable(tableName);
            return true;
        } catch (Exception e) {
            logger.error("Cannot access DynamoDB table {}: {}", tableName, e.getMessage());
            return false;
        }
    }
    
    /**
     * Checks if the DynamoDB has sufficient capacity for operations.
     * This is a simplified check that could be expanded with actual capacity analysis.
     * 
     * @return true if there is sufficient capacity, false otherwise
     */
    public boolean hasSufficientCapacity() {
        try {
            // This is a simplified implementation that always returns true
            // In a real system, you might check provisioned capacity vs consumed capacity
            // Or check if there have been any throttling events recently
            return true;
        } catch (Exception e) {
            logger.error("Failed to check DynamoDB capacity: {}", e.getMessage());
            return false;
        }
    }
}