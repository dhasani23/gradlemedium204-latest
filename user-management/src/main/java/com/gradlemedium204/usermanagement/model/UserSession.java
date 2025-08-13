package com.gradlemedium204.usermanagement.model;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.Table;

/**
 * Entity representing active user sessions for session management.
 * This class stores information about active user sessions including session tokens,
 * client details, and expiration information.
 */
@Entity
@Table(name = "user_sessions")
public class UserSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "session_token", nullable = false, unique = true, length = 255)
    private String sessionToken;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean active = true;

    /**
     * Default constructor required by JPA
     */
    public UserSession() {
        // Required by JPA
    }

    /**
     * Creates a user session with specified parameters
     *
     * @param user The associated user
     * @param sessionToken The unique session token
     * @param ipAddress The IP address of the client
     * @param userAgent The user agent string of the client
     * @param expiresAt The timestamp when this session will expire
     */
    public UserSession(User user, String sessionToken, String ipAddress, String userAgent, LocalDateTime expiresAt) {
        this.user = user;
        this.sessionToken = sessionToken;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.expiresAt = expiresAt;
    }

    /**
     * Sets the creation timestamp when persisting the entity
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Get the session ID
     *
     * @return The unique session identifier
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the session ID
     *
     * @param id The unique session identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the associated user
     *
     * @return The user associated with this session
     */
    public User getUser() {
        return user;
    }

    /**
     * Set the associated user
     *
     * @param user The user to associate with this session
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Get the session token
     *
     * @return The unique session token
     */
    public String getSessionToken() {
        return sessionToken;
    }

    /**
     * Set the session token
     *
     * @param sessionToken The unique session token to set
     */
    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    /**
     * Get the IP address of the client
     *
     * @return The IP address string
     */
    public String getIpAddress() {
        return ipAddress;
    }

    /**
     * Set the IP address of the client
     *
     * @param ipAddress The IP address to set
     */
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    /**
     * Get the user agent string
     *
     * @return The user agent string from the client
     */
    public String getUserAgent() {
        return userAgent;
    }

    /**
     * Set the user agent string
     *
     * @param userAgent The user agent string to set
     */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /**
     * Get the creation timestamp
     *
     * @return The timestamp when this session was created
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Set the creation timestamp
     *
     * @param createdAt The creation timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Get the expiration timestamp
     *
     * @return The timestamp when this session expires
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /**
     * Set the expiration timestamp
     *
     * @param expiresAt The expiration timestamp to set
     */
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    /**
     * Check if this session is marked as active
     *
     * @return true if the session is active, false otherwise
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Set whether this session is active
     *
     * @param active true to mark the session as active, false otherwise
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Check if the session has expired
     *
     * @return true if the current time is after the expiration time, false otherwise
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * Invalidate this session by setting active to false
     */
    public void invalidate() {
        this.active = false;
    }

    /**
     * Extends the session expiry time by the specified number of minutes
     *
     * @param minutes The number of minutes to extend the session
     * @return true if the session was extended, false if it was already expired
     */
    public boolean extendSession(int minutes) {
        if (isExpired()) {
            return false;
        }
        this.expiresAt = this.expiresAt.plusMinutes(minutes);
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        UserSession that = (UserSession) o;
        
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "UserSession{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", sessionToken='" + sessionToken + '\'' +
                ", ipAddress='" + ipAddress + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", active=" + active +
                '}';
    }
}