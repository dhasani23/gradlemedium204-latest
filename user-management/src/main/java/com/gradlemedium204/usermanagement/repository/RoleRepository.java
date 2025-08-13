package com.gradlemedium204.usermanagement.repository;

import com.gradlemedium204.usermanagement.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Role entity data access operations.
 * Provides standard JPA methods and custom queries for Role-specific operations.
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Find a role by its unique name.
     * 
     * @param name the name of the role to find
     * @return an Optional containing the role if found, or empty if not found
     */
    Optional<Role> findByName(String name);
    
    /**
     * Check if a role with the specified name exists.
     * This is more efficient than findByName when only checking existence.
     * 
     * @param name the name to check for
     * @return true if a role with the name exists, false otherwise
     */
    boolean existsByName(String name);
    
    /**
     * Find all roles sorted by name in ascending order.
     * Useful for displaying roles in alphabetical order in UIs.
     * 
     * @return list of roles ordered by name
     */
    List<Role> findAllByOrderByNameAsc();
    
    // TODO: Add method to find roles by authority when needed
    
    /**
     * Custom query method to find all default system roles could be added here
     * For example: List<Role> findBySystemDefaultTrue();
     */
}