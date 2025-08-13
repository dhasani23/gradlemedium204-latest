package com.gradlemedium204.usermanagement.model;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity class representing user preferences and settings.
 * This class stores various user configuration options including notification
 * preferences, language, timezone and UI theme settings.
 */
@Entity
@Table(name = "user_preferences")
public class UserPreferences implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "language", length = 10)
    private String language;

    @Column(name = "timezone", length = 50)
    private String timezone;

    @Column(name = "email_notifications")
    private boolean emailNotifications;

    @Column(name = "sms_notifications")
    private boolean smsNotifications;

    @Column(name = "push_notifications")
    private boolean pushNotifications;

    @Column(name = "theme", length = 20)
    private String theme;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Default constructor for JPA
     */
    public UserPreferences() {
        // Default constructor required by JPA
    }

    /**
     * Constructor with user parameter to create preferences for a specific user
     * 
     * @param user The user associated with these preferences
     */
    public UserPreferences(User user) {
        this.user = user;
        this.language = "en"; // Default language
        this.timezone = "UTC"; // Default timezone
        this.emailNotifications = true; // Default to true for email notifications
        this.smsNotifications = false;
        this.pushNotifications = true;
        this.theme = "default";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Get the preferences ID
     * 
     * @return The unique identifier for these preferences
     */
    public Long getId() {
        return id;
    }

    /**
     * Get the associated user
     * 
     * @return The user these preferences belong to
     */
    public User getUser() {
        return user;
    }

    /**
     * Set the user associated with these preferences
     * 
     * @param user The user to associate with these preferences
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Get the preferred language
     * 
     * @return The preferred language code (e.g., "en", "es", "fr")
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Set the preferred language
     * 
     * @param language The preferred language code to set
     */
    public void setLanguage(String language) {
        this.language = language;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Get the user's timezone
     * 
     * @return The timezone string
     */
    public String getTimezone() {
        return timezone;
    }

    /**
     * Set the user's timezone
     * 
     * @param timezone The timezone to set
     */
    public void setTimezone(String timezone) {
        this.timezone = timezone;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Check if email notifications are enabled
     * 
     * @return True if email notifications are enabled, false otherwise
     */
    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    /**
     * Check if email notifications are enabled (alternative method name)
     * 
     * @return True if email notifications are enabled, false otherwise
     */
    public boolean isEmailNotificationsEnabled() {
        return emailNotifications;
    }

    /**
     * Set whether email notifications are enabled
     * 
     * @param emailNotifications True to enable email notifications, false to disable
     */
    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Check if SMS notifications are enabled
     * 
     * @return True if SMS notifications are enabled, false otherwise
     */
    public boolean isSmsNotifications() {
        return smsNotifications;
    }

    /**
     * Check if SMS notifications are enabled (alternative method name)
     * 
     * @return True if SMS notifications are enabled, false otherwise
     */
    public boolean isSmsNotificationsEnabled() {
        return smsNotifications;
    }

    /**
     * Set whether SMS notifications are enabled
     * 
     * @param smsNotifications True to enable SMS notifications, false to disable
     */
    public void setSmsNotifications(boolean smsNotifications) {
        this.smsNotifications = smsNotifications;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Check if push notifications are enabled
     * 
     * @return True if push notifications are enabled, false otherwise
     */
    public boolean isPushNotifications() {
        return pushNotifications;
    }

    /**
     * Check if push notifications are enabled (alternative method name)
     * 
     * @return True if push notifications are enabled, false otherwise
     */
    public boolean isPushNotificationsEnabled() {
        return pushNotifications;
    }

    /**
     * Set whether push notifications are enabled
     * 
     * @param pushNotifications True to enable push notifications, false to disable
     */
    public void setPushNotifications(boolean pushNotifications) {
        this.pushNotifications = pushNotifications;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Get the UI theme preference
     * 
     * @return The theme name
     */
    public String getTheme() {
        return theme;
    }

    /**
     * Set the UI theme preference
     * 
     * @param theme The theme name to set
     */
    public void setTheme(String theme) {
        this.theme = theme;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Get the creation timestamp
     * 
     * @return The creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Get the last update timestamp
     * 
     * @return The last update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    /**
     * Update the 'updated_at' timestamp to the current time
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserPreferences that = (UserPreferences) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "UserPreferences{" +
                "id=" + id +
                ", user=" + (user != null ? user.getId() : null) +
                ", language='" + language + '\'' +
                ", timezone='" + timezone + '\'' +
                ", emailNotifications=" + emailNotifications +
                ", smsNotifications=" + smsNotifications +
                ", pushNotifications=" + pushNotifications +
                ", theme='" + theme + '\'' +
                '}';
    }
}