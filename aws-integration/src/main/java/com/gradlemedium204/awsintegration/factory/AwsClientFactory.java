package com.gradlemedium204.awsintegration.factory;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder.EndpointConfiguration;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.gradlemedium204.awsintegration.config.AwsProperties;

/**
 * Factory class for creating and configuring AWS service clients.
 * Provides methods to create pre-configured clients for SNS, SQS, and DynamoDB
 * using the configuration properties specified in AwsProperties.
 *
 * This factory centralizes the client creation logic to ensure consistent
 * configuration across all AWS services used in the application.
 *
 * @since 1.0.0
 */
public class AwsClientFactory {

    /**
     * AWS configuration properties
     */
    private final AwsProperties awsProperties;

    /**
     * Constructor that initializes the factory with AWS properties.
     *
     * @param awsProperties AWS configuration properties
     */
    public AwsClientFactory(AwsProperties awsProperties) {
        this.awsProperties = awsProperties;
    }

    /**
     * Creates and configures an Amazon SNS client.
     *
     * @return Configured AmazonSNS client
     */
    public AmazonSNS createSnsClient() {
        ClientConfiguration clientConfig = createClientConfiguration();
        
        AmazonSNSClientBuilder builder = AmazonSNSClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(createCredentials()))
                .withClientConfiguration(clientConfig);
                
        // Use endpoint if specified, otherwise use region
        if (awsProperties.getSnsEndpoint() != null && !awsProperties.getSnsEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new EndpointConfiguration(awsProperties.getSnsEndpoint(), awsProperties.getRegion())
            );
        } else {
            builder.withRegion(awsProperties.getRegion());
        }
        
        return builder.build();
    }

    /**
     * Creates and configures an Amazon SQS client.
     *
     * @return Configured AmazonSQS client
     */
    public AmazonSQS createSqsClient() {
        ClientConfiguration clientConfig = createClientConfiguration();
        
        AmazonSQSClientBuilder builder = AmazonSQSClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(createCredentials()))
                .withClientConfiguration(clientConfig);
                
        // Use endpoint if specified, otherwise use region
        if (awsProperties.getSqsEndpoint() != null && !awsProperties.getSqsEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new EndpointConfiguration(awsProperties.getSqsEndpoint(), awsProperties.getRegion())
            );
        } else {
            builder.withRegion(awsProperties.getRegion());
        }
        
        return builder.build();
    }

    /**
     * Creates and configures an Amazon DynamoDB client.
     *
     * @return Configured AmazonDynamoDB client
     */
    public AmazonDynamoDB createDynamoDbClient() {
        ClientConfiguration clientConfig = createClientConfiguration();
        
        AmazonDynamoDBClientBuilder builder = AmazonDynamoDBClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(createCredentials()))
                .withClientConfiguration(clientConfig);
                
        // Use endpoint if specified, otherwise use region
        if (awsProperties.getDynamoDbEndpoint() != null && !awsProperties.getDynamoDbEndpoint().isEmpty()) {
            builder.withEndpointConfiguration(
                    new EndpointConfiguration(awsProperties.getDynamoDbEndpoint(), awsProperties.getRegion())
            );
        } else {
            builder.withRegion(awsProperties.getRegion());
        }
        
        return builder.build();
    }

    /**
     * Creates AWS credentials using access key and secret key from properties.
     *
     * @return AWS credentials object
     */
    public AWSCredentials createCredentials() {
        // FIXME: Consider using a more secure credential provider for production environments
        String accessKey = awsProperties.getAccessKey();
        String secretKey = awsProperties.getSecretKey();
        
        if (accessKey == null || secretKey == null) {
            throw new IllegalStateException("AWS access key or secret key is not configured");
        }
        
        return new BasicAWSCredentials(accessKey, secretKey);
    }
    
    /**
     * Creates a client configuration with timeout settings from properties.
     *
     * @return ClientConfiguration with configured timeouts
     */
    private ClientConfiguration createClientConfiguration() {
        ClientConfiguration clientConfig = new ClientConfiguration();
        
        // Apply custom timeout settings if provided
        if (awsProperties.getConnectionTimeout() > 0) {
            clientConfig.setConnectionTimeout(awsProperties.getConnectionTimeout());
        }
        
        if (awsProperties.getSocketTimeout() > 0) {
            clientConfig.setSocketTimeout(awsProperties.getSocketTimeout());
        }
        
        // TODO: Add other client configuration parameters as needed
        // Such as retry policy, proxy settings, etc.
        
        return clientConfig;
    }
}