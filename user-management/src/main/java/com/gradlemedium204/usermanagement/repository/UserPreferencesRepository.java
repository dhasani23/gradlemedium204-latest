package com.gradlemedium204.usermanagement.repository;

import com.gradlemedium204.usermanagement.model.UserPreferences;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for UserPreferences entity data access operations.
 * Provides methods to find and manage user preference data with various query options.
 */
@Repository
public interface UserPreferencesRepository extends JpaRepository<UserPreferences, Long> {
    
    /**
     * Find user preferences by the associated user's ID.
     * 
     * @param userId The ID of the user whose preferences to find
     * @return Optional containing the user preferences if found, empty Optional otherwise
     */
    Optional<UserPreferences> findByUserId(Long userId);
    
    /**
     * Find user preferences by the associated user's username.
     * This is a convenience method to find preferences without first fetching the user.
     * 
     * @param username The username of the user whose preferences to find
     * @return Optional containing the user preferences if found, empty Optional otherwise
     */
    Optional<UserPreferences> findByUserUsername(String username);
    
    /**
     * Check if preferences exist for a specific user ID.
     * More efficient than fetching the full preferences object when only existence check is needed.
     * 
     * @param userId The ID of the user whose preferences to check
     * @return true if preferences exist for the specified user, false otherwise
     */
    boolean existsByUserId(Long userId);
    
    // TODO: Add query method to find users with specific notification preferences
    
    // FIXME: Optimize query performance for large user bases by adding appropriate indexes
}