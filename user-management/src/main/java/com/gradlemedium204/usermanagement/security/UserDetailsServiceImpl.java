package com.gradlemedium204.usermanagement.security;

import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of Spring Security UserDetailsService for user authentication.
 * This service is responsible for loading user-specific data during the authentication process
 * and converting our application's User entity into a Spring Security UserDetails object.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    private static final Logger logger = Logger.getLogger(UserDetailsServiceImpl.class.getName());
    
    private final UserRepository userRepository;
    
    /**
     * Constructor injection for the user repository.
     * 
     * @param userRepository repository to access user data
     */
    @Autowired
    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    /**
     * Loads a user by username for authentication purposes.
     * This method is called by Spring Security during the authentication process.
     * 
     * @param username the username to look up
     * @return a UserDetails object containing the user's security information
     * @throws UsernameNotFoundException if the user could not be found
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        logger.log(Level.INFO, "Loading user details for username: {0}", username);
        
        // Try to find user by username or email
        User user = userRepository.findByUsername(username)
                .orElseGet(() -> userRepository.findByEmail(username)
                        .orElseThrow(() -> {
                            logger.log(Level.WARNING, "User not found with username or email: {0}", username);
                            return new UsernameNotFoundException("User not found with username or email: " + username);
                        }));
        
        // Create custom user details from our user entity
        return createUserDetails(user);
    }
    
    /**
     * Creates a CustomUserDetails object from a User entity.
     * This separates the conversion logic to make it reusable and easier to test.
     * 
     * @param user the User entity to convert
     * @return a CustomUserDetails object containing the user's security information
     */
    public CustomUserDetails createUserDetails(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        
        // Check if account is enabled before creating UserDetails
        if (!user.isEnabled()) {
            logger.log(Level.WARNING, "Attempt to authenticate with disabled account: {0}", user.getUsername());
            throw new UsernameNotFoundException("User account is disabled");
        }
        
        // Check if account is locked before creating UserDetails
        if (user.isAccountLocked()) {
            logger.log(Level.WARNING, "Attempt to authenticate with locked account: {0}", user.getUsername());
            throw new UsernameNotFoundException("User account is locked");
        }
        
        logger.log(Level.FINE, "Creating CustomUserDetails for user: {0}", user.getUsername());
        return new CustomUserDetails(user);
    }
    
    // TODO: Add method to update cached authentication after user profile changes
    
    // FIXME: Consider adding cache for frequently accessed users to improve performance
}