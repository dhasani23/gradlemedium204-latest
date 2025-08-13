package com.gradlemedium204.awsintegration.config;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.AmazonSQSAsync;
import com.amazonaws.services.sqs.AmazonSQSAsyncClientBuilder;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * SQS specific configuration for queues and message consumption setup.
 * This class provides configuration beans for synchronous and asynchronous
 * Amazon SQS clients used for message queue operations.
 *
 * @since 1.0.0
 */
@Configuration
public class SqsConfig {

    private final AwsProperties awsProperties;
    private final AWSCredentialsProvider awsCredentialsProvider;
    private final ClientConfiguration clientConfiguration;

    /**
     * Constructor with required dependencies.
     *
     * @param awsProperties AWS configuration properties
     * @param awsCredentialsProvider AWS credentials provider
     * @param clientConfiguration AWS client configuration
     */
    @Autowired
    public SqsConfig(
            AwsProperties awsProperties,
            AWSCredentialsProvider awsCredentialsProvider,
            ClientConfiguration clientConfiguration) {
        this.awsProperties = awsProperties;
        this.awsCredentialsProvider = awsCredentialsProvider;
        this.clientConfiguration = clientConfiguration;
    }

    /**
     * Configures and provides a synchronous Amazon SQS client bean.
     * This client can be used for synchronous operations on SQS queues.
     *
     * @return AmazonSQS client for synchronous SQS operations
     */
    @Bean
    public AmazonSQS sqsClient() {
        AmazonSQSClientBuilder builder = AmazonSQSClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withClientConfiguration(clientConfiguration);

        // Configure region
        if (StringUtils.hasText(awsProperties.getRegion())) {
            builder.withRegion(awsProperties.getRegion());
        } else {
            builder.withRegion(Regions.US_EAST_1); // Default region if not specified
        }

        // Configure custom endpoint if provided (useful for local development with LocalStack)
        if (StringUtils.hasText(awsProperties.getSqsEndpoint())) {
            builder.withEndpointConfiguration(
                    new AmazonSQSClientBuilder.EndpointConfiguration(
                            awsProperties.getSqsEndpoint(),
                            awsProperties.getRegion()
                    )
            );
        }

        // TODO: Add support for configuring request queue size when needed
        // TODO: Consider adding custom request handlers for logging or metrics
        
        return builder.build();
    }

    /**
     * Configures and provides an asynchronous Amazon SQS client bean.
     * This client can be used for asynchronous, non-blocking operations 
     * on SQS queues for improved throughput in high-volume scenarios.
     *
     * @return AmazonSQSAsync client for asynchronous SQS operations
     */
    @Bean
    public AmazonSQSAsync sqsAsyncClient() {
        AmazonSQSAsyncClientBuilder builder = AmazonSQSAsyncClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withClientConfiguration(clientConfiguration);

        // Configure region
        if (StringUtils.hasText(awsProperties.getRegion())) {
            builder.withRegion(awsProperties.getRegion());
        } else {
            builder.withRegion(Regions.US_EAST_1); // Default region if not specified
        }

        // Configure custom endpoint if provided (useful for local development with LocalStack)
        if (StringUtils.hasText(awsProperties.getSqsEndpoint())) {
            builder.withEndpointConfiguration(
                    new AmazonSQSAsyncClientBuilder.EndpointConfiguration(
                            awsProperties.getSqsEndpoint(),
                            awsProperties.getRegion()
                    )
            );
        }

        // FIXME: Need to implement proper shutdown handling for async client
        // FIXME: Consider tuning thread pool size for async operations based on expected load
        
        return builder.build();
    }
}