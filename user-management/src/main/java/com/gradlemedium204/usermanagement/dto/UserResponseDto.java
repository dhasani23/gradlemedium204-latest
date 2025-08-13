package com.gradlemedium204.usermanagement.dto;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Data transfer object for user response data.
 * 
 * This class represents a DTO for transferring user data in API responses.
 * It contains only the necessary user information to be exposed to clients,
 * omitting sensitive data like passwords.
 */
public class UserResponseDto {

    // User identifier
    private Long id;
    
    // User's login username
    private String username;
    
    // User's email address
    private String email;
    
    // User's first name
    private String firstName;
    
    // User's last name
    private String lastName;
    
    // Account status (enabled/disabled)
    private boolean enabled;
    
    // Set of user roles as strings
    private Set<String> roles = new HashSet<>();
    
    // Timestamp when user was created
    private LocalDateTime createdAt;
    
    /**
     * Default constructor
     */
    public UserResponseDto() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Constructor with all fields
     * 
     * @param id User identifier
     * @param username Username
     * @param email Email address
     * @param firstName First name
     * @param lastName Last name
     * @param enabled Account status
     * @param roles User roles
     * @param createdAt Creation timestamp
     */
    public UserResponseDto(Long id, String username, String email, String firstName, 
                          String lastName, boolean enabled, Set<String> roles, 
                          LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.enabled = enabled;
        this.roles = roles != null ? roles : new HashSet<>();
        this.createdAt = createdAt;
    }
    
    /**
     * Get the user ID
     * 
     * @return User identifier
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Set the user ID
     * 
     * @param id User identifier
     */
    public void setId(Long id) {
        this.id = id;
    }
    
    /**
     * Get the username
     * 
     * @return User's username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Set the username
     * 
     * @param username User's username
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Get the email address
     * 
     * @return User's email
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Set the email address
     * 
     * @param email User's email
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Get the first name
     * 
     * @return User's first name
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * Set the first name
     * 
     * @param firstName User's first name
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    /**
     * Get the last name
     * 
     * @return User's last name
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * Set the last name
     * 
     * @param lastName User's last name
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    /**
     * Get the full name (combination of first and last name)
     * 
     * @return User's full name
     */
    public String getFullName() {
        // Return first + last name, handling null values
        StringBuilder fullName = new StringBuilder();
        
        if (firstName != null && !firstName.isEmpty()) {
            fullName.append(firstName);
        }
        
        if (lastName != null && !lastName.isEmpty()) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(lastName);
        }
        
        return fullName.toString();
    }
    
    /**
     * Check if the account is enabled
     * 
     * @return true if account is enabled, false otherwise
     */
    public boolean isEnabled() {
        return enabled;
    }
    
    /**
     * Set the account enabled status
     * 
     * @param enabled Account status
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    /**
     * Get the user roles
     * 
     * @return Set of role names
     */
    public Set<String> getRoles() {
        return roles;
    }
    
    /**
     * Set the user roles
     * 
     * @param roles Set of role names
     */
    public void setRoles(Set<String> roles) {
        this.roles = roles != null ? roles : new HashSet<>();
    }
    
    /**
     * Get the creation timestamp
     * 
     * @return Time when user was created
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Set the creation timestamp
     * 
     * @param createdAt Time when user was created
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * Add a role to the user's roles set
     * 
     * @param role Role name to add
     */
    public void addRole(String role) {
        if (role != null && !role.isEmpty()) {
            this.roles.add(role);
        }
    }
    
    /**
     * Remove a role from the user's roles set
     * 
     * @param role Role name to remove
     * @return true if role was removed, false if role was not in the set
     */
    public boolean removeRole(String role) {
        return this.roles.remove(role);
    }
    
    /**
     * Check if user has a specific role
     * 
     * @param role Role name to check
     * @return true if user has the role, false otherwise
     */
    public boolean hasRole(String role) {
        return this.roles.contains(role);
    }
    
    @Override
    public String toString() {
        return "UserResponseDto{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", enabled=" + enabled +
                ", roles=" + roles +
                ", createdAt=" + createdAt +
                '}';
    }
}