package com.gradlemedium204.awsintegration.config;

import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBAsync;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBAsyncClientBuilder;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DynamoDB specific configuration for table access and operations setup.
 * This class provides Spring beans for DynamoDB client access with
 * both synchronous and asynchronous capabilities.
 * 
 * @since 1.0.0
 */
@Configuration
public class DynamoDbConfig {
    
    /**
     * AWS configuration properties
     */
    private final AwsProperties awsProperties;
    
    /**
     * Constructor for DynamoDbConfig
     * 
     * @param awsProperties AWS configuration properties
     */
    @Autowired
    public DynamoDbConfig(AwsProperties awsProperties) {
        this.awsProperties = awsProperties;
    }
    
    /**
     * Configure and create a synchronous DynamoDB client bean.
     * If a custom endpoint is specified in properties, it will be used instead of default AWS endpoints.
     * 
     * @return Configured AmazonDynamoDB client
     */
    @Bean
    public AmazonDynamoDB dynamoDbClient() {
        AmazonDynamoDBClientBuilder builder = AmazonDynamoDBClientBuilder.standard();
        
        // Apply credentials if provided
        if (awsProperties.getAccessKey() != null && awsProperties.getSecretKey() != null) {
            BasicAWSCredentials credentials = new BasicAWSCredentials(
                    awsProperties.getAccessKey(),
                    awsProperties.getSecretKey());
            builder.withCredentials(new AWSStaticCredentialsProvider(credentials));
        }
        
        // Apply custom endpoint if provided, otherwise use default with region
        if (awsProperties.getDynamoDbEndpoint() != null && !awsProperties.getDynamoDbEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new AwsClientBuilder.EndpointConfiguration(
                            awsProperties.getDynamoDbEndpoint(),
                            awsProperties.getRegion()));
        } else if (awsProperties.getRegion() != null) {
            builder.withRegion(awsProperties.getRegion());
        }
        
        // Configure timeouts if specified
        // FIXME: Add client configuration with proper timeout settings
        
        return builder.build();
    }
    
    /**
     * Configure and create an asynchronous DynamoDB client bean.
     * Uses the same configuration as the synchronous client but with asynchronous capabilities.
     * 
     * @return Configured AmazonDynamoDBAsync client
     */
    @Bean
    public AmazonDynamoDBAsync dynamoDbAsyncClient() {
        AmazonDynamoDBAsyncClientBuilder builder = AmazonDynamoDBAsyncClientBuilder.standard();
        
        // Apply credentials if provided
        if (awsProperties.getAccessKey() != null && awsProperties.getSecretKey() != null) {
            BasicAWSCredentials credentials = new BasicAWSCredentials(
                    awsProperties.getAccessKey(),
                    awsProperties.getSecretKey());
            builder.withCredentials(new AWSStaticCredentialsProvider(credentials));
        }
        
        // Apply custom endpoint if provided, otherwise use default with region
        if (awsProperties.getDynamoDbEndpoint() != null && !awsProperties.getDynamoDbEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new AwsClientBuilder.EndpointConfiguration(
                            awsProperties.getDynamoDbEndpoint(),
                            awsProperties.getRegion()));
        } else if (awsProperties.getRegion() != null) {
            builder.withRegion(awsProperties.getRegion());
        }
        
        // TODO: Optimize thread pool configuration for async client
        
        // Configure timeouts if specified
        // FIXME: Add client configuration with proper timeout settings and thread pool configuration
        
        return builder.build();
    }
}