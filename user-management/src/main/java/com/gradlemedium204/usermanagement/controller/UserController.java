package com.gradlemedium204.usermanagement.controller;

import com.gradlemedium204.usermanagement.dto.UserRegistrationDto;
import com.gradlemedium204.usermanagement.dto.UserResponseDto;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.repository.UserRepository;
import com.gradlemedium204.usermanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * REST controller handling user management endpoints.
 * This controller provides APIs for user CRUD operations.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger = Logger.getLogger(UserController.class.getName());

    /**
     * User service for business logic
     */
    private final UserService userService;
    
    /**
     * User repository for direct data access when needed
     */
    private final UserRepository userRepository;

    /**
     * Constructor for dependency injection.
     *
     * @param userService User service for business logic
     * @param userRepository User repository for data access
     */
    @Autowired
    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    /**
     * Create new user account.
     * 
     * @param userRegistrationDto User registration data
     * @return ResponseEntity with created user information
     */
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@RequestBody UserRegistrationDto userRegistrationDto) {
        try {
            logger.info("Creating new user with username: " + userRegistrationDto.getUsername());
            
            // Validate registration data
            if (!userRegistrationDto.isValid()) {
                logger.warning("Invalid registration data for username: " + userRegistrationDto.getUsername());
                return ResponseEntity.badRequest().build();
            }
            
            // Delegate to service layer
            User createdUser = userService.createUser(userRegistrationDto);
            
            // Convert to DTO and return
            UserResponseDto responseDto = convertToDto(createdUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
            
        } catch (IllegalArgumentException e) {
            logger.warning("Failed to create user: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.severe("Unexpected error creating user: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get user by ID.
     * 
     * @param id User ID
     * @return ResponseEntity with user information if found
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable Long id) {
        try {
            logger.info("Fetching user with ID: " + id);
            
            Optional<User> userOptional = userService.getUserById(id);
            
            if (userOptional.isPresent()) {
                UserResponseDto responseDto = convertToDto(userOptional.get());
                return ResponseEntity.ok(responseDto);
            } else {
                logger.warning("User not found with ID: " + id);
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            logger.severe("Error fetching user with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Update user information.
     * 
     * @param id User ID
     * @param userDto User data to update
     * @return ResponseEntity with updated user information
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, @RequestBody User userDto) {
        try {
            logger.info("Updating user with ID: " + id);
            
            // Check if user exists
            Optional<User> existingUserOptional = userService.getUserById(id);
            if (!existingUserOptional.isPresent()) {
                logger.warning("User not found for update with ID: " + id);
                return ResponseEntity.notFound().build();
            }
            
            User existingUser = existingUserOptional.get();
            
            // Update fields from DTO
            // FIXME: This should use a proper UserDto class instead of the User entity directly
            existingUser.setFirstName(userDto.getFirstName());
            existingUser.setLastName(userDto.getLastName());
            existingUser.setEmail(userDto.getEmail());
            existingUser.setPhoneNumber(userDto.getPhoneNumber());
            
            // Delegate to service layer
            User updatedUser = userService.updateUser(existingUser);
            
            // Convert to DTO and return
            UserResponseDto responseDto = convertToDto(updatedUser);
            return ResponseEntity.ok(responseDto);
            
        } catch (IllegalArgumentException e) {
            logger.warning("Failed to update user: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.severe("Error updating user with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete user account.
     * 
     * @param id User ID to delete
     * @return ResponseEntity with void result
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            logger.info("Deleting user with ID: " + id);
            
            // Check if user exists
            if (!userService.getUserById(id).isPresent()) {
                logger.warning("User not found for deletion with ID: " + id);
                return ResponseEntity.notFound().build();
            }
            
            // Delegate to service layer
            userService.deleteUser(id);
            
            return ResponseEntity.noContent().build();
            
        } catch (Exception e) {
            logger.severe("Error deleting user with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get all users with pagination.
     * 
     * @param pageable Pagination information
     * @return ResponseEntity with list of users
     */
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers(Pageable pageable) {
        try {
            logger.info("Fetching all users with pagination: " + pageable);
            
            // Use Spring Data JPA's built-in pagination support
            Page<User> userPage = userRepository.findAll(pageable);
            
            // Convert to list of DTOs
            List<UserResponseDto> userDtos = userPage.getContent().stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(userDtos);
            
        } catch (Exception e) {
            logger.severe("Error fetching all users: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Enable user account.
     * 
     * @param id User ID to enable
     * @return ResponseEntity with updated user information
     */
    @PutMapping("/{id}/enable")
    public ResponseEntity<UserResponseDto> enableUser(@PathVariable Long id) {
        try {
            logger.info("Enabling user with ID: " + id);
            
            // Check if user exists
            Optional<User> existingUserOptional = userService.getUserById(id);
            if (!existingUserOptional.isPresent()) {
                logger.warning("User not found for enabling with ID: " + id);
                return ResponseEntity.notFound().build();
            }
            
            // Delegate to service layer
            userService.enableUser(id);
            
            // Get updated user and return
            Optional<User> updatedUserOptional = userService.getUserById(id);
            if (updatedUserOptional.isPresent()) {
                UserResponseDto responseDto = convertToDto(updatedUserOptional.get());
                return ResponseEntity.ok(responseDto);
            } else {
                // This should never happen since we just checked
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            
        } catch (Exception e) {
            logger.severe("Error enabling user with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Assign role to user.
     * 
     * @param id User ID
     * @param roleName Role name to assign
     * @return ResponseEntity with updated user information
     */
    @PutMapping("/{id}/roles/{roleName}")
    public ResponseEntity<UserResponseDto> assignRole(@PathVariable Long id, @PathVariable String roleName) {
        try {
            logger.info("Assigning role " + roleName + " to user with ID: " + id);
            
            // Check if user exists
            Optional<User> existingUserOptional = userService.getUserById(id);
            if (!existingUserOptional.isPresent()) {
                logger.warning("User not found for role assignment with ID: " + id);
                return ResponseEntity.notFound().build();
            }
            
            // Delegate to service layer
            userService.assignRole(id, roleName);
            
            // Get updated user and return
            Optional<User> updatedUserOptional = userService.getUserById(id);
            if (updatedUserOptional.isPresent()) {
                UserResponseDto responseDto = convertToDto(updatedUserOptional.get());
                return ResponseEntity.ok(responseDto);
            } else {
                // This should never happen since we just checked
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            
        } catch (IllegalArgumentException e) {
            logger.warning("Failed to assign role: " + e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.severe("Error assigning role to user with ID " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Helper method to convert User entity to UserResponseDto.
     * 
     * @param user User entity to convert
     * @return UserResponseDto representation
     */
    private UserResponseDto convertToDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEnabled(user.isEnabled());
        dto.setCreatedAt(user.getCreatedAt());
        
        // Convert roles to a Set of role names
        Set<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());
        dto.setRoles(roleNames);
        
        return dto;
    }
}