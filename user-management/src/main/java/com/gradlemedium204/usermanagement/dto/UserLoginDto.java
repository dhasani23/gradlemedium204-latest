package com.gradlemedium204.usermanagement.dto;

/**
 * Data transfer object for user login requests.
 * This class encapsulates the necessary information required for authenticating a user,
 * including username, password, and a remember-me flag.
 */
public class UserLoginDto {
    
    // Fields
    private String username;
    private String password;
    private boolean rememberMe;
    
    /**
     * Default constructor
     */
    public UserLoginDto() {
        // Default constructor needed for JSON deserialization
    }
    
    /**
     * Parameterized constructor to create a UserLoginDto with all fields
     * 
     * @param username the username for login
     * @param password the password for login
     * @param rememberMe flag indicating if user wants to be remembered
     */
    public UserLoginDto(String username, String password, boolean rememberMe) {
        this.username = username;
        this.password = password;
        this.rememberMe = rememberMe;
    }
    
    /**
     * Gets the username for login authentication
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Sets the username for login authentication
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Gets the password for login authentication
     * 
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Sets the password for login authentication
     * 
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Checks if the remember me functionality is enabled
     * 
     * @return true if remember me is enabled, false otherwise
     */
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    /**
     * Sets the remember me flag
     * 
     * @param rememberMe the remember me flag to set
     */
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
    
    @Override
    public String toString() {
        // Security note: Not including password in toString for security reasons
        return "UserLoginDto{" +
                "username='" + username + '\'' +
                ", rememberMe=" + rememberMe +
                '}';
    }
}