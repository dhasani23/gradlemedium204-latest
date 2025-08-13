package com.gradlemedium204.usermanagement.controller;

import com.gradlemedium204.usermanagement.dto.AuthenticationResponseDto;
import com.gradlemedium204.usermanagement.dto.UserLoginDto;
import com.gradlemedium204.usermanagement.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * REST controller handling authentication endpoints including login and logout.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationController.class);
    
    private final AuthenticationService authenticationService;

    @Autowired
    public AuthenticationController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Authenticate user and return JWT token
     *
     * @param loginDto User login credentials
     * @param request HTTP request
     * @return Authentication response with JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponseDto> login(
            @RequestBody UserLoginDto loginDto,
            HttpServletRequest request) {
        
        logger.debug("Processing login request for username: {}", loginDto.getUsername());
        
        try {
            // Extract client IP for tracking/security
            String clientIp = request.getRemoteAddr();
            String userAgent = request.getHeader("User-Agent");
            
            // Add IP and user agent to context for enhanced security tracking
            // TODO: Implement secure context handling to track login attempts
            
            AuthenticationResponseDto authResponse = authenticationService.authenticate(loginDto);
            
            // Create user session with the IP address
            // FIXME: Create proper session object with IP and user agent for full audit trail
            
            logger.info("User {} successfully authenticated from IP {}", 
                    loginDto.getUsername(), clientIp);
            
            return ResponseEntity.ok(authResponse);
        } catch (Exception e) {
            logger.error("Authentication failed for username: {}", loginDto.getUsername(), e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * Logout user and invalidate session
     *
     * @param request HTTP request containing the authentication token
     * @return Empty response with status
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        try {
            // Extract the token from Authorization header
            String authHeader = request.getHeader("Authorization");
            
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                
                // Invalidate the session
                authenticationService.logout(token);
                
                logger.info("User logged out successfully");
                return ResponseEntity.ok().build();
            }
            
            logger.warn("Logout attempt with missing or invalid token");
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error during logout process", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Refresh JWT token
     *
     * @param request HTTP request containing the refresh token
     * @return New authentication response with fresh JWT token
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponseDto> refreshToken(HttpServletRequest request) {
        try {
            // Extract refresh token from request
            // TODO: Implement a more secure refresh token handling mechanism
            String refreshToken = request.getHeader("Refresh-Token");
            
            if (refreshToken == null || refreshToken.isEmpty()) {
                logger.warn("Refresh token is missing in the request");
                return ResponseEntity.badRequest().build();
            }
            
            // Generate new token
            String newToken = authenticationService.refreshToken(refreshToken);
            
            // For this example, we're creating a simple response
            // In a real implementation, you would get the full user details again
            
            // FIXME: Complete implementation to include all necessary user details
            AuthenticationResponseDto authResponse = new AuthenticationResponseDto();
            authResponse.setToken(newToken);
            authResponse.setTokenType("Bearer");
            // Set other fields like userId, username, roles, etc.
            
            return ResponseEntity.ok(authResponse);
        } catch (Exception e) {
            logger.error("Error during token refresh", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    /**
     * Validate JWT token
     *
     * @param token JWT token to validate
     * @return Boolean indicating if token is valid
     */
    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestParam String token) {
        try {
            boolean isValid = authenticationService.validateToken(token);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            logger.error("Error validating token", e);
            return ResponseEntity.ok(false);
        }
    }
}