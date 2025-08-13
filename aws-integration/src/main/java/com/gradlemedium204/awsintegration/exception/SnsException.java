package com.gradlemedium204.awsintegration.exception;

/**
 * Custom exception class for SNS specific errors.
 * This exception is thrown when operations with Amazon SNS service fail or return unexpected results.
 * It includes additional context information such as the ARN of the SNS topic where the error occurred.
 */
public class SnsException extends AwsException {
    
    private static final String SNS_SERVICE_NAME = "SNS";
    private String topicArn;
    
    /**
     * Constructs an SNS exception with the specified error message.
     * The service name is automatically set to "SNS".
     * 
     * @param message the detail message
     */
    public SnsException(String message) {
        super(message, null, SNS_SERVICE_NAME);
        this.topicArn = null;
    }
    
    /**
     * Constructs an SNS exception with the specified error message and topic ARN.
     * The service name is automatically set to "SNS".
     * 
     * @param message the detail message
     * @param topicArn ARN of the SNS topic where error occurred
     */
    public SnsException(String message, String topicArn) {
        super(message, null, SNS_SERVICE_NAME);
        this.topicArn = topicArn;
    }
    
    /**
     * Constructs an SNS exception with the specified error message, cause, and topic ARN.
     * The service name is automatically set to "SNS".
     * 
     * @param message the detail message
     * @param cause the cause of this exception
     * @param topicArn ARN of the SNS topic where error occurred
     */
    public SnsException(String message, Throwable cause, String topicArn) {
        super(message, cause);
        this.topicArn = topicArn;
    }
    
    /**
     * Constructs an SNS exception with the specified error message, error code, and topic ARN.
     * The service name is automatically set to "SNS".
     * 
     * @param message the detail message
     * @param errorCode the SNS specific error code
     * @param topicArn ARN of the SNS topic where error occurred
     */
    public SnsException(String message, String errorCode, String topicArn) {
        super(message, errorCode, SNS_SERVICE_NAME);
        this.topicArn = topicArn;
    }
    
    /**
     * Returns the ARN of the SNS topic where the error occurred.
     * 
     * @return the topic ARN, may be null if not provided
     */
    public String getTopicArn() {
        return topicArn;
    }
    
    /**
     * Sets the ARN of the SNS topic where the error occurred.
     * 
     * @param topicArn ARN of the SNS topic
     */
    public void setTopicArn(String topicArn) {
        this.topicArn = topicArn;
    }
    
    /**
     * Returns a string representation of this exception including the topic ARN
     * if it is available.
     * 
     * @return a string representation of this exception
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        
        if (topicArn != null) {
            // Check if super.toString() already contains [] brackets
            if (sb.indexOf("[") > -1) {
                // Insert before closing bracket
                int closeBracketIndex = sb.lastIndexOf("]");
                sb.insert(closeBracketIndex, ", topicArn=" + topicArn);
            } else {
                sb.append(" [topicArn=").append(topicArn).append("]");
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Creates a new SnsException with the same error details but with
     * an additional context message.
     * 
     * @param contextMessage additional context information
     * @return a new SnsException with the combined message and same topic ARN
     */
    public SnsException withSnsContext(String contextMessage) {
        String combinedMessage = contextMessage + ": " + getMessage();
        SnsException newException = new SnsException(combinedMessage, getErrorCode(), this.topicArn);
        return newException;
    }
    
    /**
     * Determines if this exception is related to a specific SNS topic.
     * 
     * @return true if topic ARN is non-null, false otherwise
     */
    public boolean hasTopicInformation() {
        return topicArn != null;
    }
    
    /**
     * TODO: Add support for SNS subscription ARN for errors related to subscriptions
     * 
     * FIXME: Need to handle SNS batch operation failures more effectively by tracking
     * failed message IDs
     */
}