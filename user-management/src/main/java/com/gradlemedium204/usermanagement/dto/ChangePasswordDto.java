package com.gradlemedium204.usermanagement.dto;

import javax.validation.constraints.NotEmpty;

/**
 * Data transfer object for password change requests.
 * This class encapsulates all the necessary data needed for processing
 * a password change request, including the old password and new password information.
 */
public class ChangePasswordDto {
    
    /**
     * User's current password for verification
     */
    @NotEmpty(message = "Current password is required")
    private String currentPassword;
    
    /**
     * New password to set
     */
    @NotEmpty(message = "New password is required")
    private String newPassword;
    
    /**
     * Password confirmation to ensure correct input
     */
    @NotEmpty(message = "Confirmation password is required")
    private String confirmPassword;
    
    /**
     * Default constructor
     */
    public ChangePasswordDto() {
        // Default constructor required for Jackson JSON processing
    }
    
    /**
     * Constructor with all fields
     * 
     * @param currentPassword User's current password
     * @param newPassword New password
     * @param confirmPassword Password confirmation
     */
    public ChangePasswordDto(String currentPassword, String newPassword, String confirmPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
    
    /**
     * Get the current password
     * 
     * @return User's current password
     */
    public String getCurrentPassword() {
        return currentPassword;
    }
    
    /**
     * Set the current password
     * 
     * @param currentPassword User's current password
     */
    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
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
        return "ChangePasswordDto{" +
                "currentPassword='[PROTECTED]'" +
                ", newPassword='[PROTECTED]'" +
                ", confirmPassword='[PROTECTED]'" +
                '}';
    }
}