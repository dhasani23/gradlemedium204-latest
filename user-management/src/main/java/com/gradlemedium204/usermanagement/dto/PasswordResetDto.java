package com.gradlemedium204.usermanagement.dto;

/**
 * Data transfer object for password reset requests.
 * This class encapsulates all the necessary data needed for processing 
 * a password reset request, including the user's email, reset token, 
 * and new password information.
 */
public class PasswordResetDto {
    
    /**
     * Email address for password reset
     */
    private String email;
    
    /**
     * Password reset token
     */
    private String token;
    
    /**
     * New password
     */
    private String newPassword;
    
    /**
     * Password confirmation
     */
    private String confirmPassword;
    
    /**
     * Default constructor
     */
    public PasswordResetDto() {
        // Default constructor required for Jackson JSON processing
    }
    
    /**
     * Constructor with email and token
     * 
     * @param email User's email address
     * @param token Password reset token
     */
    public PasswordResetDto(String email, String token) {
        this.email = email;
        this.token = token;
    }
    
    /**
     * Constructor with all fields
     * 
     * @param email User's email address
     * @param token Password reset token
     * @param newPassword New password
     * @param confirmPassword Password confirmation
     */
    public PasswordResetDto(String email, String token, String newPassword, String confirmPassword) {
        this.email = email;
        this.token = token;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
    
    /**
     * Get the email address
     * 
     * @return User's email address
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Set the email address
     * 
     * @param email User's email address
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Get the password reset token
     * 
     * @return Password reset token
     */
    public String getToken() {
        return token;
    }
    
    /**
     * Set the password reset token
     * 
     * @param token Password reset token
     */
    public void setToken(String token) {
        this.token = token;
    }
    
    /**
     * Get the new password
     * 
     * @return New password
     */
    public String getNewPassword() {
        return newPassword;
    }
    
    /**
     * Set the new password
     * 
     * @param newPassword New password
     */
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
    
    /**
     * Get the password confirmation
     * 
     * @return Password confirmation
     */
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    /**
     * Set the password confirmation
     * 
     * @param confirmPassword Password confirmation
     */
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
    
    /**
     * Check if new password and confirmation match
     * 
     * @return true if passwords match, false otherwise
     */
    public boolean isPasswordMatching() {
        // Check for null values first to avoid NullPointerException
        if (newPassword == null || confirmPassword == null) {
            return false;
        }
        return newPassword.equals(confirmPassword);
    }
    
    @Override
    public String toString() {
        // Hide sensitive information in toString for security
        return "PasswordResetDto{" +
                "email='" + email + '\'' +
                ", token='" + token + '\'' +
                ", newPassword='[PROTECTED]'" +
                ", confirmPassword='[PROTECTED]'" +
                '}';
    }
}