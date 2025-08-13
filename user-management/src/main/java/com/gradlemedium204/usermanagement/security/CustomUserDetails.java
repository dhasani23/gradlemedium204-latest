package com.gradlemedium204.usermanagement.security;

import com.gradlemedium204.usermanagement.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.stream.Collectors;

/**
 * Custom implementation of UserDetails for Spring Security integration.
 * This class adapts our User entity to Spring Security's authentication system
 * by implementing the UserDetails interface and providing the necessary methods
 * for authentication and authorization.
 */
public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;
    
    // The User entity this details object is wrapping
    private final User user;
    
    // Cached authorities to avoid recalculating on every access
    private final Collection<? extends GrantedAuthority> authorities;

    /**
     * Constructs a CustomUserDetails object from a User entity.
     * Maps the user's roles and associated authorities to Spring Security GrantedAuthority objects.
     * 
     * @param user The User entity to adapt to Spring Security
     */
    public CustomUserDetails(User user) {
        this.user = user;
        
        // Convert user roles and their authorities to Spring Security GrantedAuthority objects
        HashSet<SimpleGrantedAuthority> auths = new HashSet<>();
        
        // Add role-based authorities (prefixed with ROLE_)
        user.getRoles().forEach(role -> {
            auths.add(new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()));
            
            // Add all permissions from each role
            role.getAuthorities().forEach(authority -> 
                auths.add(new SimpleGrantedAuthority(authority))
            );
        });
        
        this.authorities = auths;
    }

    /**
     * Returns the authorities granted to the user.
     * This includes both role-based authorities (prefixed with ROLE_)
     * and specific permissions associated with those roles.
     *
     * @return the authorities granted to the user
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Returns the password used to authenticate the user.
     *
     * @return the password
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /**
     * Returns the username used to authenticate the user.
     *
     * @return the username
     */
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    /**
     * Indicates whether the user's account has expired.
     * In this implementation, accounts don't expire.
     *
     * @return true if the user's account is valid (not expired), false otherwise
     */
    @Override
    public boolean isAccountNonExpired() {
        // For simplicity, we'll consider all accounts as non-expired
        // This could be extended to check an expiration date in the User entity
        return true;
    }

    /**
     * Indicates whether the user is locked or unlocked.
     *
     * @return true if the user is not locked, false otherwise
     */
    @Override
    public boolean isAccountNonLocked() {
        // Return the inverse of the accountLocked flag
        return !user.isAccountLocked();
    }

    /**
     * Indicates whether the user's credentials (password) has expired.
     * In this implementation, credentials don't expire.
     *
     * @return true if the user's credentials are valid (not expired), false otherwise
     */
    @Override
    public boolean isCredentialsNonExpired() {
        // For simplicity, we'll consider all credentials as non-expired
        // This could be extended to check a password expiration date in the User entity
        // FIXME: Implement password expiration policy
        return true;
    }

    /**
     * Indicates whether the user is enabled or disabled.
     *
     * @return true if the user is enabled, false otherwise
     */
    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }
    
    /**
     * Gets the underlying User entity.
     * This allows access to user details beyond what's defined in the UserDetails interface.
     *
     * @return the user entity
     */
    public User getUser() {
        return user;
    }
    
    /**
     * Gets the user's email address.
     * Convenience method to access email directly.
     *
     * @return the user's email
     */
    public String getEmail() {
        return user.getEmail();
    }
    
    /**
     * Gets the user's full name.
     * Convenience method to access the full name directly.
     *
     * @return the user's full name
     */
    public String getFullName() {
        return user.getFullName();
    }
    
    /**
     * Gets the user's ID.
     * Convenience method to access user ID directly.
     *
     * @return the user's ID
     */
    public Long getId() {
        return user.getId();
    }
    
    /**
     * Checks if the user has a specific authority.
     *
     * @param authority the authority to check for
     * @return true if the user has the specified authority, false otherwise
     */
    public boolean hasAuthority(String authority) {
        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(a -> a.equals(authority));
    }
    
    /**
     * Checks if the user has a specific role.
     * Note: This checks for a role name without the ROLE_ prefix, but the
     * authorities internally have the ROLE_ prefix added.
     *
     * @param role the role to check for (without ROLE_ prefix)
     * @return true if the user has the specified role, false otherwise
     */
    public boolean hasRole(String role) {
        return hasAuthority("ROLE_" + role.toUpperCase());
    }
    
    @Override
    public String toString() {
        return "CustomUserDetails{" +
                "username='" + getUsername() + '\'' +
                ", authorities=" + authorities +
                ", enabled=" + isEnabled() +
                ", accountNonLocked=" + isAccountNonLocked() +
                '}';
    }
}