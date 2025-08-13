package com.gradlemedium204.usermanagement.service;

import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.model.UserSession;
import com.gradlemedium204.usermanagement.repository.UserSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service managing user sessions including creation, validation, and cleanup.
 * This service handles all aspects of user session management including:
 * - Creating new sessions when users authenticate
 * - Validating session tokens
 * - Invalidating sessions during logout
 * - Retrieving active sessions for a user
 * - Cleaning up expired sessions
 */
@Service
public class UserSessionService {

    private final UserSessionRepository userSessionRepository;
    
    // Default session duration in minutes (24 hours)
    @Value("${user.session.duration:1440}")
    private int sessionDuration;
    
    // Default cleanup threshold in days (7 days)
    @Value("${user.session.cleanup.threshold:7}")
    private int cleanupThresholdDays;

    /**
     * Constructor for dependency injection
     * 
     * @param userSessionRepository Repository for user session operations
     */
    @Autowired
    public UserSessionService(UserSessionRepository userSessionRepository) {
        this.userSessionRepository = userSessionRepository;
    }

    /**
     * Creates a new user session for an authenticated user
     *
     * @param user The user who is being authenticated
     * @param ipAddress IP address of the client
     * @param userAgent User agent string from the client browser
     * @return The newly created user session
     */
    @Transactional
    public UserSession createSession(User user, String ipAddress, String userAgent) {
        // Generate a random session token
        String sessionToken = generateSessionToken();
        
        // Calculate expiration time based on configured session duration
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(sessionDuration);
        
        // Create and persist new session
        UserSession userSession = new UserSession(user, sessionToken, ipAddress, userAgent, expiresAt);
        
        return userSessionRepository.save(userSession);
    }

    /**
     * Validates if a session token is valid (exists, is active, and not expired)
     *
     * @param sessionToken The session token to validate
     * @return true if the session is valid, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean validateSession(String sessionToken) {
        if (sessionToken == null || sessionToken.trim().isEmpty()) {
            return false;
        }
        
        Optional<UserSession> sessionOpt = userSessionRepository.findBySessionToken(sessionToken);
        if (!sessionOpt.isPresent()) {
            return false;
        }
        
        UserSession session = sessionOpt.get();
        return session.isActive() && !session.isExpired();
    }

    /**
     * Invalidates a session (marks it as inactive)
     *
     * @param sessionToken The session token to invalidate
     */
    @Transactional
    public void invalidateSession(String sessionToken) {
        Optional<UserSession> sessionOpt = userSessionRepository.findBySessionToken(sessionToken);
        sessionOpt.ifPresent(session -> {
            session.invalidate();
            userSessionRepository.save(session);
        });
    }

    /**
     * Retrieves all active sessions for a specific user
     *
     * @param userId The user ID to look up sessions for
     * @return List of active user sessions
     */
    @Transactional(readOnly = true)
    public List<UserSession> getActiveSessionsForUser(Long userId) {
        return userSessionRepository.findByUserIdAndActiveTrue(userId);
    }

    /**
     * Cleans up expired sessions by marking them as inactive
     * This method is also scheduled to run automatically at a configured interval
     */
    @Transactional
    @Scheduled(cron = "${user.session.cleanup.cron:0 0 0 * * ?}") // Default: midnight every day
    public void cleanupExpiredSessions() {
        LocalDateTime now = LocalDateTime.now();
        
        // Find expired but still active sessions
        List<UserSession> expiredSessions = userSessionRepository.findByExpiresAtBefore(now);
        
        // Mark them as inactive
        for (UserSession session : expiredSessions) {
            if (session.isActive()) {
                session.invalidate();
                userSessionRepository.save(session);
            }
        }
        
        // Remove old inactive sessions that have been expired for longer than the threshold
        LocalDateTime cleanupThreshold = now.minusDays(cleanupThresholdDays);
        userSessionRepository.deleteByExpiresAtBeforeAndActiveFalse(cleanupThreshold);
    }
    
    /**
     * Generates a random session token
     * 
     * @return A random UUID-based token
     */
    private String generateSessionToken() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Get a session by token
     * 
     * @param sessionToken The session token to look up
     * @return Optional containing the session if found
     */
    @Transactional(readOnly = true)
    public Optional<UserSession> getSessionByToken(String sessionToken) {
        return userSessionRepository.findBySessionToken(sessionToken);
    }
    
    /**
     * Extends the expiration time of an active session
     * 
     * @param sessionToken The token of the session to extend
     * @param additionalMinutes The number of minutes to add to the expiration time
     * @return true if the session was extended, false if the session couldn't be found or is inactive/expired
     */
    @Transactional
    public boolean extendSession(String sessionToken, int additionalMinutes) {
        if (additionalMinutes <= 0) {
            return false;
        }
        
        Optional<UserSession> sessionOpt = userSessionRepository.findBySessionToken(sessionToken);
        if (!sessionOpt.isPresent() || !sessionOpt.get().isActive() || sessionOpt.get().isExpired()) {
            return false;
        }
        
        UserSession session = sessionOpt.get();
        boolean extended = session.extendSession(additionalMinutes);
        
        if (extended) {
            userSessionRepository.save(session);
            return true;
        }
        
        return false;
    }
    
    /**
     * Invalidates all active sessions for a specific user (used during password change, etc.)
     * 
     * @param userId The ID of the user whose sessions should be invalidated
     * @return The number of sessions that were invalidated
     */
    @Transactional
    public int invalidateAllUserSessions(Long userId) {
        List<UserSession> activeSessions = userSessionRepository.findByUserIdAndActiveTrue(userId);
        int count = 0;
        
        for (UserSession session : activeSessions) {
            session.invalidate();
            userSessionRepository.save(session);
            count++;
        }
        
        return count;
    }
    
    // TODO: Add analytics methods to track session statistics

    // FIXME: Consider using a cache for frequently accessed sessions to improve performance
}