package com.gradlemedium204.usermanagement.service;

import com.gradlemedium204.usermanagement.dto.AuthenticationResponseDto;
import com.gradlemedium204.usermanagement.dto.UserLoginDto;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.model.UserSession;
import com.gradlemedium204.usermanagement.repository.UserRepository;
import com.gradlemedium204.usermanagement.repository.UserSessionRepository;
import com.gradlemedium204.usermanagement.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service handling user authentication, login, logout, and token management.
 * Responsible for authenticating users and managing their sessions.
 */
@Service
public class AuthenticationService {

    private static final Logger logger = Logger.getLogger(AuthenticationService.class.getName());

    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;

    /**
     * Constructor for dependency injection
     *
     * @param userRepository User repository for data access
     * @param userSessionRepository Repository for user session management
     * @param authenticationManager Spring authentication manager
     * @param jwtTokenUtil JWT token utility
     */
    @Autowired
    public AuthenticationService(UserRepository userRepository, 
                                UserSessionRepository userSessionRepository,
                                AuthenticationManager authenticationManager, 
                                JwtTokenUtil jwtTokenUtil) {
        this.userRepository = userRepository;
        this.userSessionRepository = userSessionRepository;
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    /**
     * Authenticate user and generate token
     *
     * @param loginDto User login data transfer object
     * @return Authentication response with token and user details
     * @throws BadCredentialsException if authentication fails
     */
    public AuthenticationResponseDto authenticate(UserLoginDto loginDto) {
        logger.info("Authenticating user: " + loginDto.getUsername());
        
        try {
            // Authenticate with Spring Security
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginDto.getUsername(), 
                    loginDto.getPassword()
                )
            );
            
            // Get user details after successful authentication
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            
            // Find the user entity
            Optional<User> userOptional = userRepository.findByUsername(loginDto.getUsername());
            
            if (!userOptional.isPresent()) {
                logger.warning("User not found after authentication: " + loginDto.getUsername());
                throw new BadCredentialsException("User not found");
            }
            
            User user = userOptional.get();
            
            // Generate JWT token
            String jwtToken = jwtTokenUtil.generateToken(userDetails);
            
            // Create user session
            String ipAddress = "0.0.0.0"; // In a real app, this would be extracted from the request
            UserSession session = createUserSession(user, jwtToken, ipAddress);
            
            // Extract roles from user details
            Set<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
            
            // Create and return response
            AuthenticationResponseDto responseDto = new AuthenticationResponseDto();
            responseDto.setToken(jwtToken);
            responseDto.setExpiresAt(session.getExpiresAt());
            responseDto.setUserId(user.getId());
            responseDto.setUsername(user.getUsername());
            responseDto.setRoles(roles);
            responseDto.setSessionToken(session.getSessionToken());
            
            return responseDto;
            
        } catch (BadCredentialsException e) {
            logger.log(Level.WARNING, "Authentication failed for user: " + loginDto.getUsername(), e);
            throw e;
        }
    }

    /**
     * Logout user and invalidate session
     *
     * @param sessionToken Session token to invalidate
     */
    public void logout(String sessionToken) {
        logger.info("Logging out session: " + sessionToken);
        
        Optional<UserSession> sessionOptional = userSessionRepository.findBySessionToken(sessionToken);
        
        if (sessionOptional.isPresent()) {
            UserSession session = sessionOptional.get();
            session.setActive(false);
            userSessionRepository.save(session);
            logger.info("Session invalidated successfully");
        } else {
            logger.warning("Session not found for logout: " + sessionToken);
            // Consider throwing an exception or handling this case
        }
    }

    /**
     * Validate JWT token
     *
     * @param token JWT token to validate
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            // Extract username from token
            String username = jwtTokenUtil.extractUsername(token);
            
            // Check if user exists
            Optional<User> userOptional = userRepository.findByUsername(username);
            
            if (!userOptional.isPresent()) {
                logger.warning("User not found for token validation: " + username);
                return false;
            }
            
            // Check if token is expired
            Date expiration = jwtTokenUtil.extractExpiration(token);
            if (expiration.before(new Date())) {
                logger.warning("Token expired for user: " + username);
                return false;
            }
            
            // Check if token is associated with an active session
            // TODO: Implement a more efficient way to validate token against sessions
            
            return true;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error validating token", e);
            return false;
        }
    }

    /**
     * Refresh JWT token
     *
     * @param token Current JWT token to refresh
     * @return New JWT token
     */
    public String refreshToken(String token) {
        logger.info("Refreshing token");
        
        try {
            // Check if token is valid first
            if (!validateToken(token)) {
                logger.warning("Cannot refresh invalid token");
                throw new IllegalArgumentException("Invalid token cannot be refreshed");
            }
            
            // Extract username from token
            String username = jwtTokenUtil.extractUsername(token);
            
            // Find user
            Optional<User> userOptional = userRepository.findByUsername(username);
            
            if (!userOptional.isPresent()) {
                logger.warning("User not found for token refresh: " + username);
                throw new IllegalArgumentException("User not found");
            }
            
            // Refresh token
            String newToken = jwtTokenUtil.refreshToken(token);
            
            // Update session with new token
            // FIXME: This could lead to multiple active sessions if not handled properly
            Optional<UserSession> sessionOptional = userSessionRepository.findBySessionToken(token);
            if (sessionOptional.isPresent()) {
                UserSession session = sessionOptional.get();
                session.setSessionToken(newToken);
                session.setExpiresAt(LocalDateTime.now().plusHours(24)); // Use actual expiration from token
                userSessionRepository.save(session);
            }
            
            return newToken;
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error refreshing token", e);
            throw new RuntimeException("Error refreshing token", e);
        }
    }

    /**
     * Create new user session
     *
     * @param user User entity
     * @param token JWT token
     * @param ipAddress IP address of the client
     * @return Created user session
     */
    public UserSession createUserSession(User user, String token, String ipAddress) {
        logger.info("Creating user session for user: " + user.getUsername());
        
        UserSession session = new UserSession();
        session.setUser(user);
        session.setSessionToken(token);
        session.setIpAddress(ipAddress);
        session.setCreatedAt(LocalDateTime.now());
        
        // Set expiration 24 hours from now
        // TODO: Make this configurable or extract from token
        session.setExpiresAt(LocalDateTime.now().plusHours(24));
        
        session.setActive(true);
        session.setUserAgent("Unknown"); // In a real app, this would be set from the request
        
        return userSessionRepository.save(session);
    }
}