package com.gradlemedium204.usermanagement.repository;

import com.gradlemedium204.usermanagement.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for UserProfile entity data access operations.
 * This interface provides methods to query user profiles by various criteria.
 * It extends JpaRepository to inherit standard CRUD operations for the UserProfile entity.
 */
@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    
    /**
     * Find a user profile by the associated user's ID
     * 
     * @param userId The ID of the user whose profile is being searched
     * @return An Optional containing the user profile if found, or empty if not found
     */
    Optional<UserProfile> findByUserId(Long userId);
    
    /**
     * Find a user profile by the associated user's username
     * 
     * @param username The username of the user whose profile is being searched
     * @return An Optional containing the user profile if found, or empty if not found
     */
    Optional<UserProfile> findByUserUsername(String username);
    
    /**
     * Check if a profile exists for a particular user ID
     * 
     * @param userId The ID of the user to check for an existing profile
     * @return true if a profile exists for the user, false otherwise
     */
    boolean existsByUserId(Long userId);
    
    // TODO: Add methods for advanced profile search functionality
    
    // FIXME: Consider adding pagination support for queries returning multiple profiles
}