package com.gradlemedium204.usermanagement.repository;

import com.gradlemedium204.usermanagement.model.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for PasswordResetToken entity data access operations.
 * Provides methods to find, manage, and clean up password reset tokens.
 */
@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    /**
     * Find a password reset token by its token string value
     * 
     * @param token The token string to search for
     * @return An Optional containing the PasswordResetToken if found, empty otherwise
     */
    Optional<PasswordResetToken> findByToken(String token);
    
    /**
     * Find all unused password reset tokens for a specific user
     * This is useful for listing active reset requests or canceling previous ones
     * when a new request is made
     * 
     * @param userId The ID of the user
     * @return A list of unused password reset tokens for the specified user
     */
    List<PasswordResetToken> findByUserIdAndUsedFalse(Long userId);
    
    /**
     * Delete all expired tokens that have been used
     * This method helps in cleaning up the database by removing tokens that are
     * no longer needed (both expired and already used)
     * 
     * @param dateTime The datetime threshold for expiration (tokens expiring before this time will be deleted)
     */
    void deleteByExpiresAtBeforeAndUsedTrue(LocalDateTime dateTime);
    
    // TODO: Consider adding a method to count active tokens for a user
    
    // TODO: Add a method to find all expired tokens for cleanup batch jobs
}