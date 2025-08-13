package com.gradlemedium204.awsintegration.exception;

/**
 * Custom exception class for SQS specific errors.
 * This exception extends the base AwsException and provides additional 
 * context specific to Amazon Simple Queue Service (SQS) operations.
 * It includes information about the queue URL where the error occurred.
 */
public class SqsException extends AwsException {
    
    private final String queueUrl;
    
    /**
     * Constructs an SQS exception with the specified error message.
     * The queue URL is set to null.
     * 
     * @param message the detail message
     */
    public SqsException(String message) {
        // Call parent constructor with message and set SQS as the service name
        super(message, null, "SQS");
        this.queueUrl = null;
    }
    
    /**
     * Constructs an SQS exception with the specified error message and queue URL.
     * This constructor allows specifying the queue URL where the error occurred.
     * 
     * @param message the detail message
     * @param queueUrl URL of the SQS queue where error occurred
     */
    public SqsException(String message, String queueUrl) {
        // Call parent constructor with message and set SQS as the service name
        super(message, null, "SQS");
        this.queueUrl = queueUrl;
    }
    
    /**
     * Constructs an SQS exception with the specified error message, cause, and queue URL.
     * This constructor is useful when wrapping another exception.
     * 
     * @param message the detail message
     * @param cause the cause of this exception
     * @param queueUrl URL of the SQS queue where error occurred
     */
    public SqsException(String message, Throwable cause, String queueUrl) {
        super(message, cause);
        this.queueUrl = queueUrl;
    }
    
    /**
     * Constructs an SQS exception with the specified error message, AWS error code, and queue URL.
     * This constructor is useful when specific AWS error codes are available.
     * 
     * @param message the detail message
     * @param errorCode the AWS specific error code
     * @param queueUrl URL of the SQS queue where error occurred
     */
    public SqsException(String message, String errorCode, String queueUrl) {
        super(message, errorCode, "SQS");
        this.queueUrl = queueUrl;
    }
    
    /**
     * Returns the URL of the SQS queue where the error occurred.
     * 
     * @return the queue URL, may be null if not provided
     */
    public String getQueueUrl() {
        return queueUrl;
    }
    
    /**
     * Returns a string representation of this exception including the queue URL
     * if it is available.
     * 
     * @return a string representation of this exception
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        
        if (queueUrl != null) {
            // If the parent's toString() already has AWS details in square brackets
            if (sb.toString().contains("]")) {
                // Insert queue information before the closing bracket
                int bracketIndex = sb.lastIndexOf("]");
                sb.insert(bracketIndex, ", queueUrl=" + queueUrl);
            } else {
                // Otherwise add new square brackets with queue information
                sb.append(" [queueUrl=").append(queueUrl).append("]");
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Creates a new SqsException with the same queue URL but with
     * an additional context message. This is useful for adding more context to an existing
     * SQS exception without losing the original error information.
     * 
     * @param contextMessage additional context information
     * @return a new SqsException with the combined message and same queue URL
     */
    public SqsException withQueueContext(String contextMessage) {
        String combinedMessage = contextMessage + ": " + getMessage();
        return new SqsException(combinedMessage, this.queueUrl);
    }
    
    /**
     * Determines if this exception contains queue-specific information.
     * 
     * @return true if queue URL is non-null, false otherwise
     */
    public boolean hasQueueDetails() {
        return queueUrl != null;
    }
    
    /**
     * TODO: Add support for SQS-specific error details like message IDs and receipt handles
     * 
     * FIXME: Need to handle escaped characters in queue URLs when displaying in toString()
     */
}