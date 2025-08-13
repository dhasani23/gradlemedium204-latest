package com.gradlemedium204.awsintegration.util;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class providing common AWS operations and helper methods.
 * This class contains methods for validating AWS regions, generating
 * message IDs, and parsing various AWS resource identifiers.
 */
public final class AwsUtils {

    // Common AWS regions - this is not an exhaustive list
    private static final Set<String> VALID_REGIONS = new HashSet<>(Arrays.asList(
            "us-east-1", "us-east-2", "us-west-1", "us-west-2",
            "ca-central-1", "eu-west-1", "eu-west-2", "eu-west-3",
            "eu-central-1", "eu-north-1", "ap-northeast-1", "ap-northeast-2", 
            "ap-northeast-3", "ap-southeast-1", "ap-southeast-2",
            "ap-south-1", "sa-east-1"));

    // Regex patterns
    private static final Pattern TOPIC_ARN_PATTERN = 
            Pattern.compile("arn:aws:sns:[a-z0-9-]+:[0-9]+:([a-zA-Z0-9-_]+)");
    private static final Pattern QUEUE_URL_PATTERN = 
            Pattern.compile("https://sqs\\.[a-z0-9-]+\\.amazonaws\\.com/[0-9]+/([a-zA-Z0-9-_]+)");
    private static final Pattern ACCESS_KEY_PATTERN = 
            Pattern.compile("^[A-Z0-9]{20}$");
    private static final Pattern SECRET_KEY_PATTERN = 
            Pattern.compile("^[A-Za-z0-9+/]{40}$");

    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private AwsUtils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Validates if the provided region is a valid AWS region.
     * 
     * @param region The AWS region to validate
     * @return true if the region is valid, false otherwise
     */
    public static boolean isValidRegion(String region) {
        if (region == null || region.trim().isEmpty()) {
            return false;
        }
        
        return VALID_REGIONS.contains(region.toLowerCase());
    }

    /**
     * Generates a unique message ID for AWS services.
     * Uses UUID to create a unique identifier prefixed with 'msg-'.
     * 
     * @return A unique message ID string
     */
    public static String generateMessageId() {
        return "msg-" + UUID.randomUUID().toString();
    }

    /**
     * Extracts the topic name from an AWS SNS topic ARN.
     * 
     * Example:
     * Input: "arn:aws:sns:us-east-1:123456789012:my-topic"
     * Output: "my-topic"
     * 
     * @param topicArn The ARN of the SNS topic
     * @return The topic name extracted from the ARN, or null if the ARN is invalid
     */
    public static String parseTopicArn(String topicArn) {
        if (topicArn == null || topicArn.trim().isEmpty()) {
            return null;
        }
        
        Matcher matcher = TOPIC_ARN_PATTERN.matcher(topicArn);
        if (matcher.matches()) {
            return matcher.group(1);
        }
        
        // If the pattern doesn't match, try a simpler approach for non-standard ARNs
        // FIXME: This simplified approach may fail with complex ARNs - needs more robust parsing
        String[] parts = topicArn.split(":");
        if (parts.length >= 6) {
            return parts[5];
        }
        
        return null;
    }

    /**
     * Extracts the queue name from an AWS SQS queue URL.
     * 
     * Example:
     * Input: "https://sqs.us-east-1.amazonaws.com/123456789012/my-queue"
     * Output: "my-queue"
     * 
     * @param queueUrl The URL of the SQS queue
     * @return The queue name extracted from the URL, or null if the URL is invalid
     */
    public static String parseQueueName(String queueUrl) {
        if (queueUrl == null || queueUrl.trim().isEmpty()) {
            return null;
        }
        
        Matcher matcher = QUEUE_URL_PATTERN.matcher(queueUrl);
        if (matcher.matches()) {
            return matcher.group(1);
        }
        
        // If the pattern doesn't match, try a simpler approach
        // TODO: Consider adding support for FIFO queues (ending with .fifo)
        String[] parts = queueUrl.split("/");
        if (parts.length > 0) {
            return parts[parts.length - 1];
        }
        
        return null;
    }

    /**
     * Validates the format of AWS credentials (access key and secret key).
     * 
     * @param accessKey The AWS access key to validate
     * @param secretKey The AWS secret key to validate
     * @return true if both credentials are valid, false otherwise
     */
    public static boolean validateCredentials(String accessKey, String secretKey) {
        if (accessKey == null || accessKey.trim().isEmpty() || 
                secretKey == null || secretKey.trim().isEmpty()) {
            return false;
        }
        
        boolean validAccessKey = ACCESS_KEY_PATTERN.matcher(accessKey).matches();
        boolean validSecretKey = SECRET_KEY_PATTERN.matcher(secretKey).matches();
        
        return validAccessKey && validSecretKey;
    }
}