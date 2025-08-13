package com.gradlemedium204.usermanagement.controller;

import com.gradlemedium204.usermanagement.dto.ChangePasswordDto;
import com.gradlemedium204.usermanagement.dto.PasswordResetDto;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.service.PasswordService;
import com.gradlemedium204.usermanagement.service.UserNotificationService;
import com.gradlemedium204.usermanagement.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.security.Principal;
import java.util.Optional;

/**
 * REST controller handling password-related endpoints including reset functionality.
 * This controller provides endpoints for password reset requests, password reset confirmation,
 * password change for authenticated users, and validation of password reset tokens.
 */
@RestController
@RequestMapping("/api/password")
public class PasswordController {

    private static final Logger logger = LoggerFactory.getLogger(PasswordController.class);
    
    private final PasswordService passwordService;
    private final UserNotificationService userNotificationService;
    private final UserService userService;
    
    /**
     * Constructor for dependency injection
     * 
     * @param passwordService Service for password operations
     * @param userNotificationService Service for sending notifications
     * @param userService Service for user operations
     */
    @Autowired
    public PasswordController(
            PasswordService passwordService, 
            UserNotificationService userNotificationService,
            UserService userService) {
        this.passwordService = passwordService;
        this.userNotificationService = userNotificationService;
        this.userService = userService;
    }
    
    /**
     * Request a password reset token for the given email address.
     * If the email exists, a reset token is generated and sent to the user.
     * 
     * @param email Email address of the user requesting password reset
     * @return ResponseEntity with success message or error status
     */
    @PostMapping("/reset/request")
    public ResponseEntity<String> requestPasswordReset(@RequestParam String email) {
        logger.info("Password reset requested for email: {}", email);
        
        try {
            // Generate token
            String token = passwordService.generateResetToken(email);
            
            // If token is null, the email wasn't found but we don't reveal this
            if (token == null) {
                logger.debug("No user found for email: {}", email);
                // For security reasons, always return success message even if email not found
                return ResponseEntity.ok("If your email is in our system, you will receive a password reset link shortly.");
            }
            
            // Get user to send notification
            Optional<User> userOpt = userService.findByEmail(email);
            if (userOpt.isPresent()) {
                // Send notification with token
                userNotificationService.sendPasswordResetEmail(userOpt.get(), token);
            }
            
            return ResponseEntity.ok("Password reset instructions have been sent to your email address.");
        } catch (Exception e) {
            logger.error("Error during password reset request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while processing your request. Please try again later.");
        }
    }
    
    /**
     * Reset a user's password using the provided token and new password.
     * 
     * @param passwordResetDto DTO containing token and new password information
     * @return ResponseEntity with success message or error status
     */
    @PostMapping("/reset/confirm")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody PasswordResetDto passwordResetDto) {
        logger.info("Processing password reset confirmation");
        
        try {
            // Validate password match
            if (!passwordResetDto.isPasswordMatching()) {
                return ResponseEntity.badRequest().body("New password and confirmation do not match.");
            }
            
            // Reset password
            passwordService.resetPassword(passwordResetDto);
            
            logger.info("Password reset successful");
            return ResponseEntity.ok("Your password has been reset successfully. You can now log in with your new password.");
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid password reset attempt: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error during password reset", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while resetting your password. Please try again later.");
        }
    }
    
    /**
     * Change password for an authenticated user.
     * 
     * @param changePasswordDto DTO containing current and new password information
     * @param principal Currently authenticated user
     * @return ResponseEntity with success message or error status
     */
    @PostMapping("/change")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody ChangePasswordDto changePasswordDto,
            Principal principal) {
        
        logger.info("Password change requested for user: {}", principal.getName());
        
        try {
            // Check if passwords match
            if (!changePasswordDto.isPasswordMatching()) {
                return ResponseEntity.badRequest().body("New password and confirmation do not match.");
            }
            
            // Get user by username
            Optional<User> userOpt = userService.findByUsername(principal.getName());
            if (!userOpt.isPresent()) {
                logger.warn("User not found for authenticated principal: {}", principal.getName());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
            }
            
            User user = userOpt.get();
            
            // Change the password
            passwordService.changePassword(
                    user.getId(), 
                    changePasswordDto.getCurrentPassword(), 
                    changePasswordDto.getNewPassword()
            );
            
            logger.info("Password changed successfully for user: {}", principal.getName());
            
            // FIXME: Consider sending notification to user about password change for security
            
            return ResponseEntity.ok("Your password has been changed successfully.");
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid password change attempt: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error during password change", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while changing your password. Please try again later.");
        }
    }
    
    /**
     * Validate a password reset token.
     * This endpoint allows the front-end to check if a token is still valid before showing
     * the password reset form.
     * 
     * @param token The password reset token to validate
     * @return ResponseEntity with Boolean result of validation
     */
    @GetMapping("/reset/validate")
    public ResponseEntity<Boolean> validateResetToken(@RequestParam String token) {
        logger.info("Validating password reset token");
        
        try {
            boolean isValid = passwordService.validateResetToken(token);
            
            // Return the validation result
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            logger.error("Error validating token", e);
            // In case of error, return false to indicate invalid token
            return ResponseEntity.ok(false);
        }
    }
    
    /**
     * Internal endpoint to clean up expired password reset tokens.
     * This endpoint should be secured and only accessible to administrators or automated jobs.
     * 
     * @return ResponseEntity with count of removed tokens
     */
    @DeleteMapping("/reset/cleanup")
    // TODO: Add proper authorization checks to this endpoint
    public ResponseEntity<String> cleanupExpiredTokens() {
        logger.info("Cleaning up expired password reset tokens");
        
        try {
            int count = passwordService.cleanupExpiredTokens();
            return ResponseEntity.ok("Removed " + count + " expired password reset tokens.");
        } catch (Exception e) {
            logger.error("Error cleaning up tokens", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while cleaning up expired tokens.");
        }
    }
}