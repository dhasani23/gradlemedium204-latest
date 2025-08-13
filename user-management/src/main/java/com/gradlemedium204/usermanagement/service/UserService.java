package com.gradlemedium204.usermanagement.service;

import com.gradlemedium204.usermanagement.dto.UserRegistrationDto;
import com.gradlemedium204.usermanagement.model.Role;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.repository.RoleRepository;
import com.gradlemedium204.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Service class providing core user management operations including CRUD operations.
 * This service handles user creation, retrieval, updates, and deletion along with
 * user account status management and role assignment.
 */
@Service
public class UserService {

    private static final Logger logger = Logger.getLogger(UserService.class.getName());
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for dependency injection.
     *
     * @param userRepository Repository for User entity data access
     * @param roleRepository Repository for Role entity data access
     * @param passwordEncoder Service for password encryption
     */
    @Autowired
    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a new user account based on registration information.
     * Performs validation checks and encrypts the password before saving.
     *
     * @param userRegistrationDto Data transfer object containing registration information
     * @return The created User entity
     * @throws IllegalArgumentException if username or email already exists
     */
    @Transactional
    public User createUser(UserRegistrationDto userRegistrationDto) {
        // Validate username and email uniqueness
        if (userRepository.existsByUsername(userRegistrationDto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        if (userRepository.existsByEmail(userRegistrationDto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        // Create new user instance
        User user = new User();
        user.setUsername(userRegistrationDto.getUsername());
        user.setEmail(userRegistrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(userRegistrationDto.getPassword()));
        user.setFirstName(userRegistrationDto.getFirstName());
        user.setLastName(userRegistrationDto.getLastName());
        user.setPhoneNumber(userRegistrationDto.getPhoneNumber());
        user.setEnabled(true);
        user.setAccountLocked(false);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        // Assign default role - assume "USER" is a default role
        // TODO: Make default role configurable via properties
        Optional<Role> defaultRole = roleRepository.findByName("USER");
        Set<Role> roles = new HashSet<>();
        defaultRole.ifPresent(roles::add);
        user.setRoles(roles);
        
        return userRepository.save(user);
    }

    /**
     * Retrieves a user by their unique identifier.
     *
     * @param id The user ID
     * @return Optional containing the user if found
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Retrieves a user by their username.
     *
     * @param username The username to search for
     * @return Optional containing the user if found
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Retrieves a user by their email address.
     *
     * @param email The email to search for
     * @return Optional containing the user if found
     */
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Updates user information.
     * This method updates all fields except for sensitive ones like password.
     *
     * @param user The updated user entity
     * @return The saved user entity
     * @throws IllegalArgumentException if user doesn't exist
     */
    @Transactional
    public User updateUser(User user) {
        // Ensure the user exists
        if (!userRepository.existsById(user.getId())) {
            throw new IllegalArgumentException("User not found with ID: " + user.getId());
        }
        
        // Get existing user to preserve sensitive fields
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + user.getId()));
        
        // Update fields but preserve password, roles, and audit fields
        user.setPassword(existingUser.getPassword());
        user.setRoles(existingUser.getRoles());
        user.setCreatedAt(existingUser.getCreatedAt());
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    /**
     * Deletes a user by their ID.
     *
     * @param id The ID of the user to delete
     * @throws IllegalArgumentException if user doesn't exist
     */
    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found with ID: " + id);
        }
        
        userRepository.deleteById(id);
        logger.info("User deleted with ID: " + id);
    }

    /**
     * Enables a user account.
     *
     * @param id The ID of the user to enable
     * @throws IllegalArgumentException if user doesn't exist
     */
    @Transactional
    public void enableUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        
        user.setEnabled(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        logger.info("User enabled with ID: " + id);
    }

    /**
     * Locks a user account.
     *
     * @param id The ID of the user to lock
     * @throws IllegalArgumentException if user doesn't exist
     */
    @Transactional
    public void lockUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        
        user.setAccountLocked(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        logger.info("User locked with ID: " + id);
    }

    /**
     * Assigns a role to a user.
     *
     * @param userId The ID of the user
     * @param roleName The name of the role to assign
     * @throws IllegalArgumentException if user or role doesn't exist
     */
    @Transactional
    public void assignRole(Long userId, String roleName) {
        // Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));
        
        // Get role
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Role not found with name: " + roleName));
        
        // Add role to user if not already assigned
        Set<Role> roles = user.getRoles();
        if (roles == null) {
            roles = new HashSet<>();
            user.setRoles(roles);
        }
        
        // Check if role is already assigned
        if (roles.stream().anyMatch(r -> r.getName().equals(roleName))) {
            logger.info("Role " + roleName + " already assigned to user with ID: " + userId);
            return;
        }
        
        roles.add(role);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        logger.info("Role " + roleName + " assigned to user with ID: " + userId);
    }
    
    /**
     * Finds a user by their email address.
     * Alias for getUserByEmail for consistent method naming.
     *
     * @param email The email to search for
     * @return Optional containing the user if found
     */
    public Optional<User> findByEmail(String email) {
        return getUserByEmail(email);
    }

    /**
     * Finds a user by their username.
     * Alias for getUserByUsername for consistent method naming.
     *
     * @param username The username to search for
     * @return Optional containing the user if found
     */
    public Optional<User> findByUsername(String username) {
        return getUserByUsername(username);
    }

    /**
     * FIXME: Need to implement batch user operations for better performance
     * when dealing with multiple users simultaneously
     */
    
    /**
     * TODO: Add method for removing roles from users
     */
    
    /**
     * TODO: Implement user search functionality with pagination and filtering
     */
}