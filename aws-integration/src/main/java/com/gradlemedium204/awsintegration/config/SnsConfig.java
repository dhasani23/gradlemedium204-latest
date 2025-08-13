package com.gradlemedium204.awsintegration.config;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.AmazonSNSAsync;
import com.amazonaws.services.sns.AmazonSNSAsyncClientBuilder;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * SNS specific configuration for topics and message publishing setup.
 * This class provides configuration beans for synchronous and asynchronous
 * Amazon SNS clients used for message publishing operations.
 *
 * @since 1.0.0
 */
@Configuration
public class SnsConfig {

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
    public SnsConfig(
            AwsProperties awsProperties,
            AWSCredentialsProvider awsCredentialsProvider,
            ClientConfiguration clientConfiguration) {
        this.awsProperties = awsProperties;
        this.awsCredentialsProvider = awsCredentialsProvider;
        this.clientConfiguration = clientConfiguration;
    }

    /**
     * Configures and provides a synchronous Amazon SNS client bean.
     * This client can be used for synchronous operations on SNS topics.
     *
     * @return AmazonSNS client for synchronous SNS operations
     */
    @Bean
    public AmazonSNS snsClient() {
        AmazonSNSClientBuilder builder = AmazonSNSClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withClientConfiguration(clientConfiguration);

        // Configure region
        if (StringUtils.hasText(awsProperties.getRegion())) {
            builder.withRegion(awsProperties.getRegion());
        } else {
            builder.withRegion(Regions.US_EAST_1); // Default region if not specified
        }

        // Configure custom endpoint if provided (useful for local development with LocalStack)
        if (StringUtils.hasText(awsProperties.getSnsEndpoint())) {
            builder.withEndpointConfiguration(
                    new AmazonSNSClientBuilder.EndpointConfiguration(
                            awsProperties.getSnsEndpoint(),
                            awsProperties.getRegion()
                    )
            );
        }

        // TODO: Add support for client-side metrics collection
        
        return builder.build();
    }

    /**
     * Configures and provides an asynchronous Amazon SNS client bean.
     * This client can be used for asynchronous, non-blocking operations 
     * on SNS topics with improved throughput.
     *
     * @return AmazonSNSAsync client for asynchronous SNS operations
     */
    @Bean
    public AmazonSNSAsync snsAsyncClient() {
        AmazonSNSAsyncClientBuilder builder = AmazonSNSAsyncClientBuilder.standard()
                .withCredentials(awsCredentialsProvider)
                .withClientConfiguration(clientConfiguration);

        // Configure region
        if (StringUtils.hasText(awsProperties.getRegion())) {
            builder.withRegion(awsProperties.getRegion());
        } else {
            builder.withRegion(Regions.US_EAST_1); // Default region if not specified
        }

        // Configure custom endpoint if provided (useful for local development with LocalStack)
        if (StringUtils.hasText(awsProperties.getSnsEndpoint())) {
            builder.withEndpointConfiguration(
                    new AmazonSNSAsyncClientBuilder.EndpointConfiguration(
                            awsProperties.getSnsEndpoint(),
                            awsProperties.getRegion()
                    )
            );
        }

        // FIXME: Consider tuning thread pool size for async operations based on expected load
        // FIXME: Need to implement proper shutdown handling for async client
        
        return builder.build();
    }
}