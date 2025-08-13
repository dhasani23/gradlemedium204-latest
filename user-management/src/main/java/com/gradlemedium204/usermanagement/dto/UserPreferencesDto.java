package com.gradlemedium204.usermanagement.dto;

/**
 * Data transfer object for user preferences data.
 * 
 * This class is used to transfer user preference information between the
 * controller layer and the client, encapsulating user customization options
 * such as language, timezone, notification settings, and UI theme preferences.
 */
public class UserPreferencesDto {

    private String language;
    private String timezone;
    private boolean emailNotifications;
    private boolean smsNotifications;
    private boolean pushNotifications;
    private String theme;
    
    /**
     * Default constructor
     */
    public UserPreferencesDto() {
        // Default constructor
    }
    
    /**
     * Fully parameterized constructor for creating a complete preferences object
     * 
     * @param language The preferred language
     * @param timezone The user's timezone
     * @param emailNotifications Email notification preference
     * @param smsNotifications SMS notification preference 
     * @param pushNotifications Push notification preference
     * @param theme UI theme preference
     */
    public UserPreferencesDto(String language, String timezone, boolean emailNotifications, 
                           boolean smsNotifications, boolean pushNotifications, String theme) {
        this.language = language;
        this.timezone = timezone;
        this.emailNotifications = emailNotifications;
        this.smsNotifications = smsNotifications;
        this.pushNotifications = pushNotifications;
        this.theme = theme;
    }

    /**
     * Get the preferred language
     * 
     * @return The preferred language
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Set the preferred language
     * 
     * @param language The preferred language
     */
    public void setLanguage(String language) {
        this.language = language;
    }

    /**
     * Get the user's timezone
     * 
     * @return The user's timezone
     */
    public String getTimezone() {
        return timezone;
    }

    /**
     * Set the user's timezone
     * 
     * @param timezone The user's timezone
     */
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    /**
     * Check if email notifications are enabled
     * 
     * @return true if email notifications are enabled, false otherwise
     */
    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    /**
     * Check if email notifications are enabled (alternative method name)
     * 
     * @return true if email notifications are enabled, false otherwise
     */
    public boolean isEmailNotificationsEnabled() {
        return emailNotifications;
    }

    /**
     * Get the email notifications preference
     * 
     * @return The email notifications preference
     */
    public boolean getEmailNotifications() {
        return emailNotifications;
    }

    /**
     * Set the email notifications preference
     * 
     * @param emailNotifications The email notifications preference
     */
    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    /**
     * Check if SMS notifications are enabled
     * 
     * @return true if SMS notifications are enabled, false otherwise
     */
    public boolean isSmsNotifications() {
        return smsNotifications;
    }

    /**
     * Check if push notifications are enabled
     * 
     * @return true if push notifications are enabled, false otherwise
     */
    public boolean isPushNotifications() {
        return pushNotifications;
    }

    /**
     * Get the SMS notifications preference
     * 
     * @return The SMS notifications preference
     */
    public boolean getSmsNotifications() {
        return smsNotifications;
    }

    /**
     * Set the SMS notifications preference
     * 
     * @param smsNotifications The SMS notifications preference
     */
    public void setSmsNotifications(boolean smsNotifications) {
        this.smsNotifications = smsNotifications;
    }

    /**
     * Get the push notifications preference
     * 
     * @return The push notifications preference
     */
    public boolean getPushNotifications() {
        return pushNotifications;
    }

    /**
     * Set the push notifications preference
     * 
     * @param pushNotifications The push notifications preference
     */
    public void setPushNotifications(boolean pushNotifications) {
        this.pushNotifications = pushNotifications;
    }

    /**
     * Get the UI theme preference
     * 
     * @return The UI theme preference
     */
    public String getTheme() {
        return theme;
    }

    /**
     * Set the UI theme preference
     * 
     * @param theme The UI theme preference
     */
    public void setTheme(String theme) {
        this.theme = theme;
    }
    
    /**
     * TODO: Add validation methods for preference values
     * For example, validating language codes, timezone strings, etc.
     */
    
    /**
     * FIXME: Consider adding builder pattern for more complex preference objects
     * as the number of preferences might grow in the future
     */
    
    @Override
    public String toString() {
        return "UserPreferencesDto{" +
                "language='" + language + '\'' +
                ", timezone='" + timezone + '\'' +
                ", emailNotifications=" + emailNotifications +
                ", smsNotifications=" + smsNotifications +
                ", pushNotifications=" + pushNotifications +
                ", theme='" + theme + '\'' +
                '}';
    }
}