package com.gradlemedium204.awsintegration.exception;

/**
 * Custom exception class for DynamoDB specific errors.
 * This exception is thrown when operations with DynamoDB fail or return unexpected results.
 * It includes additional context information such as the table name where the error occurred.
 */
public class DynamoDbException extends AwsException {
    
    private final String tableName;
    
    /**
     * Constructs a DynamoDbException with the specified error message.
     * Table name is set to null.
     * 
     * @param message the detail message
     */
    public DynamoDbException(String message) {
        super(message, "DynamoDbError", "DynamoDB");
        this.tableName = null;
    }
    
    /**
     * Constructs a DynamoDbException with the specified error message and table name.
     * 
     * @param message the detail message
     * @param tableName the name of the DynamoDB table where the error occurred
     */
    public DynamoDbException(String message, String tableName) {
        super(message, "DynamoDbError", "DynamoDB");
        this.tableName = tableName;
    }
    
    /**
     * Constructs a DynamoDbException with the specified error message, cause, and table name.
     * 
     * @param message the detail message
     * @param cause the cause of this exception
     * @param tableName the name of the DynamoDB table where the error occurred
     */
    public DynamoDbException(String message, Throwable cause, String tableName) {
        super(message, cause);
        this.tableName = tableName;
    }
    
    /**
     * Constructs a DynamoDbException with the specified error message, error code, and table name.
     * 
     * @param message the detail message
     * @param errorCode the AWS specific error code
     * @param tableName the name of the DynamoDB table where the error occurred
     */
    public DynamoDbException(String message, String errorCode, String tableName) {
        super(message, errorCode, "DynamoDB");
        this.tableName = tableName;
    }
    
    /**
     * Returns the name of the DynamoDB table where the error occurred.
     * 
     * @return the table name, may be null if not provided
     */
    public String getTableName() {
        return tableName;
    }
    
    /**
     * Returns a string representation of this exception including the table name
     * if it is available.
     * 
     * @return a string representation of this exception
     */
    @Override
    public String toString() {
        String baseString = super.toString();
        
        if (tableName != null) {
            // Check if the base string already has AWS service details
            if (baseString.contains("]")) {
                // Insert table name before the closing bracket
                int bracketPos = baseString.lastIndexOf("]");
                return baseString.substring(0, bracketPos) + 
                       ", tableName=" + tableName + 
                       baseString.substring(bracketPos);
            } else {
                // Add table name in a new bracket
                return baseString + " [tableName=" + tableName + "]";
            }
        }
        
        return baseString;
    }
    
    /**
     * Creates a new DynamoDbException with the same table name but with
     * an additional context message.
     * 
     * @param contextMessage additional context information
     * @return a new DynamoDbException with the combined message and same table name
     */
    public DynamoDbException withContext(String contextMessage) {
        String combinedMessage = contextMessage + ": " + getMessage();
        return new DynamoDbException(combinedMessage, this.tableName);
    }
    
    /**
     * Creates a new DynamoDbException for a specific operation with the table name.
     * 
     * @param operation the operation that failed (e.g., "read", "write", "update")
     * @param tableName the name of the table involved
     * @param details additional details about the failure
     * @return a new DynamoDbException with formatted message and table name
     */
    public static DynamoDbException forOperation(String operation, String tableName, String details) {
        String message = String.format("DynamoDB %s operation failed on table '%s': %s", 
                                      operation, tableName, details);
        return new DynamoDbException(message, tableName);
    }
    
    /**
     * TODO: Add support for DynamoDB specific error types and resource metrics
     * 
     * FIXME: Need to handle conditional check failures with better error messages
     */
}