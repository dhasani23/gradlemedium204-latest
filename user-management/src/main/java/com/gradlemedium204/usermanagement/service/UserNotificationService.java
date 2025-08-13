package com.gradlemedium204.usermanagement.service;

import com.gradlemedium204.awsintegration.service.SnsService;
import com.gradlemedium204.usermanagement.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service handling user-related notifications through AWS SNS integration.
 * This service is responsible for sending various types of notification emails
 * to users through Amazon Simple Notification Service (SNS).
 */
@Service
public class UserNotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserNotificationService.class);
    
    private final SnsService snsService;
    
    @Value("${aws.sns.email.topic-arn:arn:aws:sns:us-east-1:000000000000:user-email-notifications}")
    private String emailTopicArn;
    
    @Value("${aws.sns.security.topic-arn:arn:aws:sns:us-east-1:000000000000:user-security-notifications}")
    private String securityTopicArn;

    /**
     * Constructor for dependency injection
     * 
     * @param snsService AWS SNS service for sending notifications
     */
    @Autowired
    public UserNotificationService(SnsService snsService) {
        this.snsService = snsService;
    }

    /**
     * Sends a welcome email to a newly registered user.
     * 
     * @param user The user who just registered
     */
    public void sendWelcomeEmail(User user) {
        try {
            String subject = "Welcome to GradleMedium204";
            String message = createWelcomeEmailContent(user);
            
            logger.info("Sending welcome email to user: {}", user.getUsername());
            snsService.publishWithSubject(emailTopicArn, subject, message);
            logger.debug("Welcome email notification sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Failed to send welcome email to user: {}", user.getEmail(), e);
            // TODO: Implement retry mechanism for failed notifications
        }
    }

    /**
     * Sends a password reset email containing a reset token.
     * 
     * @param user The user who requested a password reset
     * @param resetToken The token to be used for password reset
     */
    public void sendPasswordResetEmail(User user, String resetToken) {
        try {
            String subject = "Password Reset Request";
            String message = createPasswordResetEmailContent(user, resetToken);
            
            logger.info("Sending password reset email to user: {}", user.getUsername());
            snsService.publishWithSubject(emailTopicArn, subject, message);
            logger.debug("Password reset notification sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Failed to send password reset email to user: {}", user.getEmail(), e);
            // FIXME: Current error handling doesn't notify the user if SNS fails
        }
    }

    /**
     * Sends an account activation email to a new user.
     * 
     * @param user The user who needs to activate their account
     */
    public void sendAccountActivationEmail(User user) {
        try {
            String subject = "Activate Your Account";
            String message = createAccountActivationEmailContent(user);
            
            logger.info("Sending account activation email to user: {}", user.getUsername());
            snsService.publishWithSubject(emailTopicArn, subject, message);
            logger.debug("Account activation notification sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Failed to send account activation email to user: {}", user.getEmail(), e);
            // TODO: Add fallback notification method when primary method fails
        }
    }

    /**
     * Sends a security alert notification to a user.
     * 
     * @param user The user to be notified about a security event
     * @param alertMessage The security alert message
     */
    public void sendSecurityAlert(User user, String alertMessage) {
        try {
            String subject = "Security Alert: Important Information";
            String message = createSecurityAlertContent(user, alertMessage);
            
            logger.info("Sending security alert to user: {}", user.getUsername());
            // Security alerts use a different topic for higher priority
            snsService.publishWithSubject(securityTopicArn, subject, message);
            logger.debug("Security alert sent successfully to: {}", user.getEmail());
        } catch (Exception e) {
            logger.error("Failed to send security alert to user: {}", user.getEmail(), e);
            // FIXME: Critical security alerts should have a backup delivery mechanism
        }
    }
    
    /**
     * Creates the content for welcome emails.
     * 
     * @param user The target user
     * @return Formatted email content
     */
    private String createWelcomeEmailContent(User user) {
        // In a real application, this would use a template engine like Thymeleaf
        StringBuilder content = new StringBuilder();
        content.append("Dear ").append(user.getFirstName()).append(",\n\n");
        content.append("Welcome to GradleMedium204! We're excited to have you join our community.\n\n");
        content.append("Your account has been created successfully. You can now log in using your username: ");
        content.append(user.getUsername()).append("\n\n");
        content.append("If you have any questions, please don't hesitate to contact our support team.\n\n");
        content.append("Best regards,\nThe GradleMedium204 Team");
        
        return content.toString();
    }
    
    /**
     * Creates the content for password reset emails.
     * 
     * @param user The target user
     * @param resetToken The password reset token
     * @return Formatted email content
     */
    private String createPasswordResetEmailContent(User user, String resetToken) {
        // In a real application, this would use a template engine like Thymeleaf
        StringBuilder content = new StringBuilder();
        content.append("Dear ").append(user.getFirstName()).append(",\n\n");
        content.append("We received a request to reset your password. If you didn't make this request, please ignore this email.\n\n");
        content.append("To reset your password, please use the following token: ").append(resetToken).append("\n\n");
        content.append("This token will expire in 30 minutes for security reasons.\n\n");
        content.append("Best regards,\nThe GradleMedium204 Team");
        
        return content.toString();
    }
    
    /**
     * Creates the content for account activation emails.
     * 
     * @param user The target user
     * @return Formatted email content
     */
    private String createAccountActivationEmailContent(User user) {
        // In a real application, this would use a template engine like Thymeleaf
        // and would include an activation link with a token
        StringBuilder content = new StringBuilder();
        content.append("Dear ").append(user.getFirstName()).append(",\n\n");
        content.append("Thank you for registering with GradleMedium204! To activate your account, ");
        content.append("please click the activation link below:\n\n");
        content.append("https://gradlemedium204.com/activate?user=").append(user.getUsername()).append("\n\n");
        content.append("This link will expire in 24 hours.\n\n");
        content.append("Best regards,\nThe GradleMedium204 Team");
        
        return content.toString();
    }
    
    /**
     * Creates the content for security alert notifications.
     * 
     * @param user The target user
     * @param alertMessage The security alert message
     * @return Formatted email content
     */
    private String createSecurityAlertContent(User user, String alertMessage) {
        // In a real application, this would use a template engine like Thymeleaf
        StringBuilder content = new StringBuilder();
        content.append("Dear ").append(user.getFirstName()).append(",\n\n");
        content.append("SECURITY ALERT: ").append(alertMessage).append("\n\n");
        content.append("If you did not perform this action, please log in immediately ");
        content.append("and change your password or contact our support team.\n\n");
        content.append("Time of alert: ").append(java.time.LocalDateTime.now()).append("\n\n");
        content.append("Best regards,\nThe GradleMedium204 Security Team");
        
        return content.toString();
    }
}