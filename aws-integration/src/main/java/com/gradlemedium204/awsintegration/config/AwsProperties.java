package com.gradlemedium204.awsintegration.config;

/**
 * Configuration properties class for AWS service endpoints and settings.
 * Contains configuration properties used by AWS clients for connecting
 * to various AWS services like SNS, SQS, and DynamoDB.
 * 
 * @since 1.0.0
 */
public class AwsProperties {
    
    /**
     * AWS region for service endpoints
     */
    private String region;
    
    /**
     * AWS access key for authentication
     */
    private String accessKey;
    
    /**
     * AWS secret key for authentication
     */
    private String secretKey;
    
    /**
     * SNS service endpoint URL
     * Can be overridden for local development or testing
     */
    private String snsEndpoint;
    
    /**
     * SQS service endpoint URL
     * Can be overridden for local development or testing
     */
    private String sqsEndpoint;
    
    /**
     * DynamoDB service endpoint URL
     * Can be overridden for local development or testing
     */
    private String dynamoDbEndpoint;
    
    /**
     * Connection timeout in milliseconds for AWS service calls
     * Default value will be used if not specified
     */
    private int connectionTimeout;
    
    /**
     * Socket timeout in milliseconds for AWS service calls
     * Default value will be used if not specified
     */
    private int socketTimeout;
    
    /**
     * Default constructor
     */
    public AwsProperties() {
        // Default constructor
        // TODO: Consider setting default values for timeouts
    }
    
    /**
     * Gets the AWS region
     * 
     * @return the AWS region
     */
    public String getRegion() {
        return region;
    }
    
    /**
     * Sets the AWS region
     * 
     * @param region the AWS region to set
     */
    public void setRegion(String region) {
        this.region = region;
    }
    
    /**
     * Gets the AWS access key
     * 
     * @return the AWS access key
     */
    public String getAccessKey() {
        return accessKey;
    }
    
    /**
     * Sets the AWS access key
     * 
     * @param accessKey the AWS access key to set
     */
    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }
    
    /**
     * Gets the AWS secret key
     * 
     * @return the AWS secret key
     */
    public String getSecretKey() {
        return secretKey;
    }
    
    /**
     * Sets the AWS secret key
     * 
     * @param secretKey the AWS secret key to set
     */
    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }
    
    /**
     * Gets the SNS endpoint
     * 
     * @return the SNS endpoint URL
     */
    public String getSnsEndpoint() {
        return snsEndpoint;
    }
    
    /**
     * Sets the SNS endpoint
     * 
     * @param snsEndpoint the SNS endpoint URL to set
     */
    public void setSnsEndpoint(String snsEndpoint) {
        this.snsEndpoint = snsEndpoint;
    }
    
    /**
     * Gets the SQS endpoint
     * 
     * @return the SQS endpoint URL
     */
    public String getSqsEndpoint() {
        return sqsEndpoint;
    }
    
    /**
     * Sets the SQS endpoint
     * 
     * @param sqsEndpoint the SQS endpoint URL to set
     */
    public void setSqsEndpoint(String sqsEndpoint) {
        this.sqsEndpoint = sqsEndpoint;
    }
    
    /**
     * Gets the DynamoDB endpoint
     * 
     * @return the DynamoDB endpoint URL
     */
    public String getDynamoDbEndpoint() {
        return dynamoDbEndpoint;
    }
    
    /**
     * Sets the DynamoDB endpoint
     * 
     * @param dynamoDbEndpoint the DynamoDB endpoint URL to set
     */
    public void setDynamoDbEndpoint(String dynamoDbEndpoint) {
        this.dynamoDbEndpoint = dynamoDbEndpoint;
    }
    
    /**
     * Gets the connection timeout in milliseconds
     * 
     * @return the connection timeout
     */
    public int getConnectionTimeout() {
        return connectionTimeout;
    }
    
    /**
     * Sets the connection timeout in milliseconds
     * 
     * @param connectionTimeout the connection timeout to set
     */
    public void setConnectionTimeout(int connectionTimeout) {
        // FIXME: Add validation to ensure timeout is positive
        this.connectionTimeout = connectionTimeout;
    }
    
    /**
     * Gets the socket timeout in milliseconds
     * 
     * @return the socket timeout
     */
    public int getSocketTimeout() {
        return socketTimeout;
    }
    
    /**
     * Sets the socket timeout in milliseconds
     * 
     * @param socketTimeout the socket timeout to set
     */
    public void setSocketTimeout(int socketTimeout) {
        // FIXME: Add validation to ensure timeout is positive
        this.socketTimeout = socketTimeout;
    }
    
    /**
     * Returns a string representation of the AWS properties
     * Sensitive data like keys are masked for security
     * 
     * @return string representation of AWS properties
     */
    @Override
    public String toString() {
        return "AwsProperties{" +
                "region='" + region + '\'' +
                ", accessKey='********'" +
                ", secretKey='********'" +
                ", snsEndpoint='" + snsEndpoint + '\'' +
                ", sqsEndpoint='" + sqsEndpoint + '\'' +
                ", dynamoDbEndpoint='" + dynamoDbEndpoint + '\'' +
                ", connectionTimeout=" + connectionTimeout +
                ", socketTimeout=" + socketTimeout +
                '}';
    }
}