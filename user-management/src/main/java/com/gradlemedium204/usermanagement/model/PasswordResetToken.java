package com.gradlemedium204.usermanagement.model;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.Table;

/**
 * Entity for managing password reset tokens and their expiration.
 * This class is used to handle the password reset functionality by generating tokens
 * with expiration dates that users can use to reset their passwords.
 */
@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean used = false;

    /**
     * Default constructor required by JPA
     */
    public PasswordResetToken() {
        // Required by JPA
    }

    /**
     * Creates a password reset token for a specific user with a specified token and expiration period
     * 
     * @param user The user associated with this reset token
     * @param token The generated token string
     * @param expiryHours Number of hours until the token expires
     */
    public PasswordResetToken(User user, String token, int expiryHours) {
        this.user = user;
        this.token = token;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = createdAt.plusHours(expiryHours);
    }

    /**
     * Sets default values when persisting a new entity
     */
    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        
        // Default expiry of 24 hours if not set
        if (this.expiresAt == null) {
            this.expiresAt = this.createdAt.plusHours(24);
        }
    }

    /**
     * Get the token ID
     * @return The unique identifier for this token
     */
    public Long getId() {
        return id;
    }

    /**
     * Set the token ID
     * @param id The unique identifier to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Get the user associated with this token
     * @return The user who requested the password reset
     */
    public User getUser() {
        return user;
    }

    /**
     * Set the user associated with this token
     * @param user The user to associate with this token
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Get the reset token
     * @return The token string used for password reset verification
     */
    public String getToken() {
        return token;
    }

    /**
     * Set the reset token
     * @param token The token string to set
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * Get the token creation timestamp
     * @return The timestamp when the token was created
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Set the token creation timestamp
     * @param createdAt The creation timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Get the token expiration timestamp
     * @return The timestamp when the token expires
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /**
     * Set the token expiration timestamp
     * @param expiresAt The expiration timestamp to set
     */
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    /**
     * Check if the token has been used
     * @return true if the token has been used, false otherwise
     */
    public boolean isUsed() {
        return used;
    }

    /**
     * Set whether the token has been used
     * @param used true to mark as used, false otherwise
     */
    public void setUsed(boolean used) {
        this.used = used;
    }

    /**
     * Mark the token as used
     * This is called when a user successfully resets their password using this token
     */
    public void markAsUsed() {
        this.used = true;
    }

    /**
     * Check if the token has expired
     * @return true if the current time is after the expiration time or if the token is already used
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt) || used;
    }

    /**
     * Calculate remaining valid time in minutes
     * @return Minutes until expiration, or 0 if already expired or used
     */
    public long getMinutesValid() {
        if (isExpired()) {
            return 0;
        }
        
        // FIXME: Handle edge cases where the difference might not fit in long
        return java.time.Duration.between(LocalDateTime.now(), expiresAt).toMinutes();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        PasswordResetToken that = (PasswordResetToken) o;
        
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "PasswordResetToken{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", token='" + (token != null ? token.substring(0, Math.min(6, token.length())) + "..." : "null") + '\'' +
                ", createdAt=" + createdAt +
                ", expiresAt=" + expiresAt +
                ", used=" + used +
                '}';
    }
}