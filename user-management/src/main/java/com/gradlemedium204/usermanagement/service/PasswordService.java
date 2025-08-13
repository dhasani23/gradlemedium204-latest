package com.gradlemedium204.usermanagement.service;

import com.gradlemedium204.usermanagement.dto.PasswordResetDto;
import com.gradlemedium204.usermanagement.model.PasswordResetToken;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.repository.PasswordResetTokenRepository;
import com.gradlemedium204.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service managing password operations including hashing, validation, and reset functionality.
 * This service handles all password-related operations such as password reset token generation,
 * validation of reset tokens, password reset, password change, and password validation.
 */
@Service
public class PasswordService {

    private static final Logger logger = Logger.getLogger(PasswordService.class.getName());
    private static final int PASSWORD_RESET_TOKEN_EXPIRATION_HOURS = 24;

    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for PasswordService with required dependencies.
     *
     * @param passwordResetTokenRepository Repository for password reset tokens
     * @param userRepository Repository for user data access
     * @param passwordEncoder Password encoder for hashing and validation
     */
    @Autowired
    public PasswordService(
            PasswordResetTokenRepository passwordResetTokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        logger.info("PasswordService initialized");
    }

    /**
     * Generates a password reset token for the user associated with the provided email.
     * Invalidates any existing active tokens for the user before creating a new one.
     *
     * @param email Email address of the user requesting password reset
     * @return The generated token string or null if user not found
     */
    @Transactional
    public String generateResetToken(String email) {
        logger.log(Level.INFO, "Generating reset token for email: {0}", email);
        
        Optional<User> userOptional = userRepository.findByEmail(email);
        if (!userOptional.isPresent()) {
            logger.log(Level.WARNING, "User not found for email: {0}", email);
            return null;
        }
        
        User user = userOptional.get();
        
        // Invalidate existing tokens for this user
        List<PasswordResetToken> existingTokens = 
                passwordResetTokenRepository.findByUserIdAndUsedFalse(user.getId());
        for (PasswordResetToken token : existingTokens) {
            token.markAsUsed();
        }
        passwordResetTokenRepository.saveAll(existingTokens);
        
        // Generate new token
        String tokenString = UUID.randomUUID().toString();
        PasswordResetToken token = new PasswordResetToken(
                user,
                tokenString,
                PASSWORD_RESET_TOKEN_EXPIRATION_HOURS
        );
        
        passwordResetTokenRepository.save(token);
        logger.log(Level.INFO, "Password reset token generated for user ID: {0}", user.getId());
        
        return tokenString;
    }

    /**
     * Validates a password reset token.
     * Checks if the token exists and is not expired.
     *
     * @param token Token string to validate
     * @return true if the token is valid, false otherwise
     */
    public boolean validateResetToken(String token) {
        logger.log(Level.INFO, "Validating reset token");
        
        Optional<PasswordResetToken> resetTokenOptional = passwordResetTokenRepository.findByToken(token);
        if (!resetTokenOptional.isPresent()) {
            logger.warning("Token not found");
            return false;
        }
        
        PasswordResetToken resetToken = resetTokenOptional.get();
        if (resetToken.isExpired()) {
            logger.warning("Token is expired");
            return false;
        }
        
        logger.info("Token is valid");
        return true;
    }

    /**
     * Resets user password using a valid token.
     * Validates the token, matches the provided passwords, and updates the user's password.
     * Marks the token as used after successful password reset.
     *
     * @param passwordResetDto Data transfer object containing token and new password information
     * @throws IllegalArgumentException if token is invalid, passwords don't match, or user not found
     */
    @Transactional
    public void resetPassword(PasswordResetDto passwordResetDto) {
        logger.info("Processing password reset request");
        
        // Validate the token
        if (!validateResetToken(passwordResetDto.getToken())) {
            throw new IllegalArgumentException("Invalid or expired password reset token");
        }
        
        // Check password matching
        if (!passwordResetDto.isPasswordMatching()) {
            throw new IllegalArgumentException("Password and confirmation do not match");
        }
        
        // Get token information
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(passwordResetDto.getToken()).get();
        User user = resetToken.getUser();
        
        // Update password
        user.setPassword(passwordEncoder.encode(passwordResetDto.getNewPassword()));
        userRepository.save(user);
        
        // Mark token as used
        resetToken.markAsUsed();
        passwordResetTokenRepository.save(resetToken);
        
        logger.log(Level.INFO, "Password reset completed for user: {0}", user.getUsername());
    }

    /**
     * Changes the password for a user if the old password is valid.
     * Validates the old password and updates to the new password if valid.
     *
     * @param userId ID of the user changing password
     * @param oldPassword Current password for verification
     * @param newPassword New password to set
     * @throws IllegalArgumentException if user not found or old password is invalid
     */
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        logger.log(Level.INFO, "Changing password for user ID: {0}", userId);
        
        Optional<User> userOptional = userRepository.findById(userId);
        if (!userOptional.isPresent()) {
            logger.warning("User not found for password change");
            throw new IllegalArgumentException("User not found");
        }
        
        User user = userOptional.get();
        
        // Validate old password
        if (!validatePassword(oldPassword, user.getPassword())) {
            logger.warning("Invalid old password provided for password change");
            throw new IllegalArgumentException("Invalid old password");
        }
        
        // Set new password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        
        logger.log(Level.INFO, "Password changed successfully for user: {0}", user.getUsername());
    }

    /**
     * Validates a raw password against an encoded password.
     * Uses the configured password encoder to check if the passwords match.
     *
     * @param rawPassword The plain-text password to validate
     * @param encodedPassword The encoded password to validate against
     * @return true if passwords match, false otherwise
     */
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        logger.fine("Validating password");
        
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        
        // Use the password encoder to verify the password
        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);
        
        logger.fine(matches ? "Password validation successful" : "Password validation failed");
        return matches;
    }
    
    /**
     * Cleans up expired and used password reset tokens.
     * This method can be scheduled to run periodically to keep the database clean.
     * 
     * @return The number of tokens removed
     */
    @Transactional
    public int cleanupExpiredTokens() {
        logger.info("Cleaning up expired password reset tokens");
        
        LocalDateTime now = LocalDateTime.now();
        
        // TODO: Implement more efficient batch deletion for large databases
        
        // Count tokens before cleanup for reporting
        long beforeCount = passwordResetTokenRepository.count();
        
        // Remove expired tokens
        passwordResetTokenRepository.deleteByExpiresAtBeforeAndUsedTrue(now);
        
        // Count tokens after cleanup
        long afterCount = passwordResetTokenRepository.count();
        long removed = beforeCount - afterCount;
        
        logger.log(Level.INFO, "Removed {0} expired tokens", removed);
        return (int) removed;
    }
}