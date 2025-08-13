package com.gradlemedium204.usermanagement.dto;

/**
 * Data transfer object for user registration requests.
 * This class is used to capture and validate user registration data from API requests.
 *
 * @author gradlemedium204
 * @version 1.0
 */
public class UserRegistrationDto {
    
    /**
     * Username for registration. Must be unique in the system.
     */
    private String username;
    
    /**
     * Email address for registration. Must be unique and valid format.
     */
    private String email;
    
    /**
     * Password for registration. Should follow security requirements.
     */
    private String password;
    
    /**
     * Password confirmation to ensure user entered password correctly.
     */
    private String confirmPassword;
    
    /**
     * User's first name.
     */
    private String firstName;
    
    /**
     * User's last name.
     */
    private String lastName;
    
    /**
     * User's phone number.
     */
    private String phoneNumber;
    
    /**
     * Default constructor.
     */
    public UserRegistrationDto() {
        // Default constructor
    }
    
    /**
     * Constructor with all fields.
     * 
     * @param username User's unique identifier
     * @param email User's email address
     * @param password User's password
     * @param confirmPassword Password confirmation
     * @param firstName User's first name
     * @param lastName User's last name
     * @param phoneNumber User's phone number
     */
    public UserRegistrationDto(String username, String email, String password, String confirmPassword, 
                              String firstName, String lastName, String phoneNumber) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.confirmPassword = confirmPassword;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
    }
    
    /**
     * Returns the username.
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Sets the username.
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Returns the email address.
     * 
     * @return the email address
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Sets the email address.
     * 
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Returns the password.
     * 
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Sets the password.
     * 
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Returns the password confirmation.
     * 
     * @return the password confirmation
     */
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    /**
     * Sets the password confirmation.
     * 
     * @param confirmPassword the password confirmation to set
     */
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
    
    /**
     * Returns the first name.
     * 
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * Sets the first name.
     * 
     * @param firstName the first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    /**
     * Returns the last name.
     * 
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * Sets the last name.
     * 
     * @param lastName the last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    /**
     * Returns the phone number.
     * 
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    /**
     * Sets the phone number.
     * 
     * @param phoneNumber the phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    /**
     * Checks if the password and confirmation password match.
     * 
     * @return true if passwords match, false otherwise
     */
    public boolean isPasswordMatching() {
        // Null check to avoid NullPointerException
        if (password == null || confirmPassword == null) {
            return false;
        }
        return password.equals(confirmPassword);
    }
    
    /**
     * Returns the full name (firstName + lastName).
     * 
     * @return the full name or empty string if both firstName and lastName are null
     */
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        
        if (firstName != null && !firstName.trim().isEmpty()) {
            fullName.append(firstName.trim());
        }
        
        if (lastName != null && !lastName.trim().isEmpty()) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(lastName.trim());
        }
        
        return fullName.toString();
    }
    
    /**
     * Validates if the registration data is complete.
     * 
     * @return true if all required fields are present
     */
    public boolean isValid() {
        // TODO: Implement more comprehensive validation logic
        return username != null && !username.isEmpty() &&
               email != null && !email.isEmpty() &&
               password != null && !password.isEmpty() &&
               isPasswordMatching();
    }
    
    @Override
    public String toString() {
        // FIXME: Don't include password in toString for security reasons
        return "UserRegistrationDto{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }
}