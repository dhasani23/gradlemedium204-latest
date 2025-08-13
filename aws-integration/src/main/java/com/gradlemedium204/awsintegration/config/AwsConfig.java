package com.gradlemedium204.awsintegration.config;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.ClientConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Main AWS configuration class that sets up AWS clients and credentials.
 * This class provides the core configuration beans needed for AWS service
 * interactions, including credentials and client configurations.
 *
 * @since 1.0.0
 */
@Configuration
public class AwsConfig {

    private final AwsProperties awsProperties;

    /**
     * Constructor with required dependencies.
     *
     * @param awsProperties AWS configuration properties
     */
    @Autowired
    public AwsConfig(AwsProperties awsProperties) {
        this.awsProperties = awsProperties;
    }

    /**
     * Configures AWS credentials using the provided access and secret keys.
     * These credentials are used for authenticating with AWS services.
     *
     * @return AWSCredentials object containing authentication information
     */
    @Bean
    public AWSCredentials awsCredentials() {
        // Create and return AWS credentials using properties
        return new BasicAWSCredentials(
                awsProperties.getAccessKey(),
                awsProperties.getSecretKey()
        );
    }

    /**
     * Configures AWS credentials provider that supplies credentials to AWS clients.
     * This provider wraps the basic credentials in a provider interface that
     * AWS clients can use to retrieve authentication information.
     *
     * @return AWSCredentialsProvider for AWS service clients
     */
    @Bean
    public AWSCredentialsProvider awsCredentialsProvider() {
        // Create credentials provider that will supply the credentials to AWS clients
        return new AWSStaticCredentialsProvider(awsCredentials());
    }

    /**
     * Configures client configuration with connection and socket timeout settings.
     * This configuration is applied to all AWS clients to ensure consistent
     * timeout behavior across all service interactions.
     *
     * @return ClientConfiguration containing AWS client configuration settings
     */
    @Bean
    public ClientConfiguration clientConfiguration() {
        ClientConfiguration clientConfig = new ClientConfiguration();
        
        // Set connection and socket timeout values from properties
        if (awsProperties.getConnectionTimeout() > 0) {
            clientConfig.setConnectionTimeout(awsProperties.getConnectionTimeout());
        }
        
        if (awsProperties.getSocketTimeout() > 0) {
            clientConfig.setSocketTimeout(awsProperties.getSocketTimeout());
        }
        
        // TODO: Add proxy configuration support if needed
        // TODO: Consider adding retry policy configuration
        
        return clientConfig;
    }
    
    // FIXME: Consider adding a way to use environment credentials for EC2/ECS deployments
    // FIXME: Add support for assuming IAM roles when needed
}