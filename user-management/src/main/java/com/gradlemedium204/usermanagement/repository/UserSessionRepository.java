package com.gradlemedium204.usermanagement.repository;

import com.gradlemedium204.usermanagement.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for UserSession entity data access operations.
 * Provides methods for finding, managing, and cleaning up user sessions.
 * 
 * This repository extends Spring Data JPA's JpaRepository to leverage built-in
 * CRUD operations and pagination support.
 */
@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    
    /**
     * Finds a user session by its unique session token
     * 
     * @param sessionToken The token string to search for
     * @return An Optional containing the UserSession if found, or empty if not found
     */
    Optional<UserSession> findBySessionToken(String sessionToken);
    
    /**
     * Finds all active sessions for a specific user
     * 
     * @param userId The ID of the user whose active sessions should be retrieved
     * @return List of active UserSession objects for the specified user
     */
    List<UserSession> findByUserIdAndActiveTrue(Long userId);
    
    /**
     * Finds all sessions that have expired before a given datetime
     * This is useful for identifying sessions that need to be cleaned up
     * 
     * @param dateTime The cutoff datetime for expiration
     * @return List of UserSession objects that have expired before the specified time
     */
    List<UserSession> findByExpiresAtBefore(LocalDateTime dateTime);
    
    /**
     * Deletes all inactive sessions that have expired before a given datetime
     * This method can be used for periodic cleanup of expired sessions
     * 
     * @param dateTime The cutoff datetime for expiration
     */
    void deleteByExpiresAtBeforeAndActiveFalse(LocalDateTime dateTime);
    
    // TODO: Add method to count active sessions per user for analytics
    
    // FIXME: Consider adding transaction support for bulk operations
}