package com.gradlemedium204.awsintegration.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Data model representing a DynamoDB item with key-value attributes.
 * This class encapsulates the structure and operations for DynamoDB items,
 * providing methods to manage the item's attributes and keys.
 */
public class DynamoDbItem {

    // Table information
    private String tableName;
    
    // Primary key components
    private String partitionKey;
    private String sortKey;
    
    // Item data
    private Map<String, Object> attributes;
    
    // Optimistic locking
    private Long version;

    /**
     * Default constructor.
     * Initializes an empty attributes map.
     */
    public DynamoDbItem() {
        this.attributes = new HashMap<>();
    }

    /**
     * Constructor with table name and partition key.
     * 
     * @param tableName    Name of the DynamoDB table
     * @param partitionKey Partition key of the item
     */
    public DynamoDbItem(String tableName, String partitionKey) {
        this();
        this.tableName = tableName;
        this.partitionKey = partitionKey;
    }
    
    /**
     * Constructor with table name, partition key and sort key.
     * 
     * @param tableName    Name of the DynamoDB table
     * @param partitionKey Partition key of the item
     * @param sortKey      Sort key of the item
     */
    public DynamoDbItem(String tableName, String partitionKey, String sortKey) {
        this(tableName, partitionKey);
        this.sortKey = sortKey;
    }

    /**
     * Add an attribute to the item.
     * 
     * @param key   The attribute key
     * @param value The attribute value
     */
    public void addAttribute(String key, Object value) {
        if (key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Attribute key cannot be null or empty");
        }
        this.attributes.put(key, value);
    }

    /**
     * Get an attribute value by key.
     * 
     * @param key The attribute key
     * @return The attribute value or null if not found
     */
    public Object getAttribute(String key) {
        return this.attributes.get(key);
    }

    /**
     * Get the DynamoDB table name.
     * 
     * @return The table name
     */
    public String getTableName() {
        return tableName;
    }

    /**
     * Set the DynamoDB table name.
     * 
     * @param tableName The table name to set
     */
    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    /**
     * Get the partition key of the item.
     * 
     * @return The partition key
     */
    public String getPartitionKey() {
        return partitionKey;
    }

    /**
     * Set the partition key of the item.
     * 
     * @param partitionKey The partition key to set
     */
    public void setPartitionKey(String partitionKey) {
        this.partitionKey = partitionKey;
    }

    /**
     * Get the sort key of the item.
     * 
     * @return The sort key
     */
    public String getSortKey() {
        return sortKey;
    }

    /**
     * Set the sort key of the item.
     * 
     * @param sortKey The sort key to set
     */
    public void setSortKey(String sortKey) {
        this.sortKey = sortKey;
    }

    /**
     * Get all attributes of the item.
     * Returns an unmodifiable view of the attributes to prevent external modification.
     * 
     * @return Unmodifiable map of attributes
     */
    public Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    /**
     * Set all attributes of the item.
     * 
     * @param attributes The attributes map to set
     */
    public void setAttributes(Map<String, Object> attributes) {
        // Create a new HashMap to avoid external reference modification
        this.attributes = new HashMap<>(attributes);
    }

    /**
     * Get the version for optimistic locking.
     * 
     * @return The version number
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Set the version for optimistic locking.
     * 
     * @param version The version number to set
     */
    public void setVersion(Long version) {
        this.version = version;
    }

    /**
     * Check if the item has a sort key defined.
     * 
     * @return true if the sort key is not null and not empty, false otherwise
     */
    public boolean hasSortKey() {
        return sortKey != null && !sortKey.isEmpty();
    }

    /**
     * Remove an attribute from the item.
     * 
     * @param key The attribute key to remove
     * @return The previous value associated with the key, or null if none
     */
    public Object removeAttribute(String key) {
        return this.attributes.remove(key);
    }

    /**
     * Check if the item contains a specific attribute.
     * 
     * @param key The attribute key to check
     * @return true if the attribute exists, false otherwise
     */
    public boolean containsAttribute(String key) {
        return this.attributes.containsKey(key);
    }

    /**
     * Clear all attributes from the item.
     * This is useful when reusing the same item object for different items.
     */
    public void clearAttributes() {
        this.attributes.clear();
    }

    /**
     * Increment the version number for optimistic locking.
     * If the version is null, it will be set to 1.
     * 
     * @return The new version number
     */
    public Long incrementVersion() {
        if (version == null) {
            version = 1L;
        } else {
            version++;
        }
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DynamoDbItem that = (DynamoDbItem) o;
        return Objects.equals(tableName, that.tableName) &&
               Objects.equals(partitionKey, that.partitionKey) &&
               Objects.equals(sortKey, that.sortKey) &&
               Objects.equals(attributes, that.attributes) &&
               Objects.equals(version, that.version);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tableName, partitionKey, sortKey, attributes, version);
    }

    @Override
    public String toString() {
        return "DynamoDbItem{" +
                "tableName='" + tableName + '\'' +
                ", partitionKey='" + partitionKey + '\'' +
                ", sortKey='" + sortKey + '\'' +
                ", attributesCount=" + attributes.size() +
                ", version=" + version +
                '}';
    }
}