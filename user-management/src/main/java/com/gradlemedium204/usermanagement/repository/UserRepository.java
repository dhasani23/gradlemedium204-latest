package com.gradlemedium204.usermanagement.repository;

import com.gradlemedium204.usermanagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity data access operations.
 * This interface provides methods for querying and manipulating User entities
 * in the database, extending Spring Data JPA's JpaRepository.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Finds a user by their username.
     * 
     * @param username the username to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Finds a user by their email address.
     * 
     * @param email the email address to search for
     * @return an Optional containing the user if found, or empty if not found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Checks if a user exists with the given username.
     * 
     * @param username the username to check
     * @return true if a user with the username exists, false otherwise
     */
    boolean existsByUsername(String username);
    
    /**
     * Checks if a user exists with the given email address.
     * 
     * @param email the email address to check
     * @return true if a user with the email exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    /**
     * Finds all users with enabled accounts.
     * 
     * @return a list of all enabled users
     */
    List<User> findByEnabledTrue();
    
    /**
     * Finds all users with non-locked accounts.
     * 
     * @return a list of all non-locked users
     */
    List<User> findByAccountLockedFalse();
    
    // TODO: Add method to find users by role
    
    // FIXME: Consider adding pagination support for large result sets
}