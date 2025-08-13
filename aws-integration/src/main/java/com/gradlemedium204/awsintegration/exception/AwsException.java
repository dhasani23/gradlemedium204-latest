package com.gradlemedium204.awsintegration.exception;

/**
 * Custom exception class for AWS service related errors.
 * This exception is thrown when operations with AWS services fail or return unexpected results.
 * It includes additional context information such as AWS error codes and the specific
 * service name that generated the error.
 */
public class AwsException extends RuntimeException {
    
    private final String errorCode;
    private final String serviceName;
    
    /**
     * Constructs an AWS exception with the specified error message.
     * Error code and service name are set to null.
     * 
     * @param message the detail message
     */
    public AwsException(String message) {
        super(message);
        this.errorCode = null;
        this.serviceName = null;
    }
    
    /**
     * Constructs an AWS exception with the specified error message and cause.
     * Error code and service name are set to null.
     * 
     * @param message the detail message
     * @param cause the cause of this exception
     */
    public AwsException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
        this.serviceName = null;
    }
    
    /**
     * Constructs an AWS exception with the specified error message, error code, and service name.
     * 
     * @param message the detail message
     * @param errorCode the AWS specific error code
     * @param serviceName the name of the AWS service that generated the error
     */
    public AwsException(String message, String errorCode, String serviceName) {
        super(message);
        this.errorCode = errorCode;
        this.serviceName = serviceName;
    }
    
    /**
     * Returns the AWS specific error code associated with this exception.
     * 
     * @return the AWS error code, may be null if not provided
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * Returns the name of the AWS service that generated the error.
     * 
     * @return the AWS service name, may be null if not provided
     */
    public String getServiceName() {
        return serviceName;
    }
    
    /**
     * Returns a string representation of this exception including the error code and service name
     * if they are available.
     * 
     * @return a string representation of this exception
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());
        
        if (errorCode != null || serviceName != null) {
            sb.append(" [");
            
            if (errorCode != null) {
                sb.append("errorCode=").append(errorCode);
                
                if (serviceName != null) {
                    sb.append(", ");
                }
            }
            
            if (serviceName != null) {
                sb.append("serviceName=").append(serviceName);
            }
            
            sb.append("]");
        }
        
        return sb.toString();
    }
    
    /**
     * Creates a new AwsException with the same error code and service name but with
     * an additional context message. This is useful for adding more context to an existing
     * AWS exception without losing the original error information.
     * 
     * @param contextMessage additional context information
     * @return a new AwsException with the combined message and same error code and service name
     */
    public AwsException withContext(String contextMessage) {
        String combinedMessage = contextMessage + ": " + getMessage();
        return new AwsException(combinedMessage, this.errorCode, this.serviceName);
    }
    
    /**
     * Determines if this exception contains AWS service-specific information (error code and service name).
     * 
     * @return true if both error code and service name are non-null, false otherwise
     */
    public boolean hasServiceSpecificDetails() {
        return errorCode != null && serviceName != null;
    }
    
    /**
     * TODO: Add support for AWS extended error information like request ID and resource IDs
     * 
     * FIXME: Current implementation doesn't handle chained exceptions with AWS error details properly
     */
}