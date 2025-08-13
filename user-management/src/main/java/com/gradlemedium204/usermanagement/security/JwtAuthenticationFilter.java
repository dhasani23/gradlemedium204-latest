package com.gradlemedium204.usermanagement.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JWT authentication filter for request processing and token validation.
 * This filter intercepts incoming HTTP requests, extracts JWT tokens from the
 * Authorization header, validates them, and sets up the Spring Security context
 * if the token is valid.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = Logger.getLogger(JwtAuthenticationFilter.class.getName());
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtTokenUtil jwtTokenUtil;

    /**
     * Constructor for JWT authentication filter.
     *
     * @param userDetailsService service to load user details
     * @param jwtTokenUtil JWT token utility for validation and parsing
     */
    @Autowired
    public JwtAuthenticationFilter(UserDetailsServiceImpl userDetailsService, JwtTokenUtil jwtTokenUtil) {
        this.userDetailsService = userDetailsService;
        this.jwtTokenUtil = jwtTokenUtil;
        logger.info("Initializing JWT Authentication Filter");
    }

    /**
     * Main filter method that processes each request exactly once.
     * Extracts JWT token, validates it, and sets up security context if valid.
     *
     * @param request incoming HTTP request
     * @param response outgoing HTTP response
     * @param filterChain filter chain to proceed with after processing
     * @throws ServletException if a servlet exception occurs
     * @throws IOException if an I/O exception occurs
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            // Extract token from request
            String jwt = extractTokenFromRequest(request);
            
            if (StringUtils.hasText(jwt)) {
                logger.fine("Processing JWT token from request");
                
                // Validate token and set authentication if valid
                validateTokenAndSetAuthentication(jwt, request);
            } else {
                logger.fine("No JWT token found in request");
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Could not set user authentication in security context", e);
        }
        
        // Continue with the filter chain regardless of token validation outcome
        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from request header.
     * Looks for the Authorization header and extracts the token without the Bearer prefix.
     *
     * @param request incoming HTTP request
     * @return the JWT token or null if not found
     */
    protected String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            logger.fine("JWT token found in Authorization header");
            return bearerToken.substring(BEARER_PREFIX.length());
        }
        
        // TODO: Consider supporting token from request parameter or cookies as fallback
        
        return null;
    }

    /**
     * Validate JWT token and set authentication in security context if valid.
     * Extracts username from token, loads user details, validates token against user details,
     * and sets up the security context if valid.
     *
     * @param token JWT token to validate
     * @param request HTTP request for authentication details
     */
    protected void validateTokenAndSetAuthentication(String token, HttpServletRequest request) {
        try {
            // Extract username from token
            String username = jwtTokenUtil.extractUsername(token);
            
            // Only proceed if username exists and no authentication is already set
            if (StringUtils.hasText(username) && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // Load user details from database
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                
                // Validate token against user details
                if (jwtTokenUtil.validateToken(token, userDetails)) {
                    logger.fine("JWT token validation successful for user: " + username);
                    
                    // Create authentication token
                    UsernamePasswordAuthenticationToken authentication = 
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    
                    // Set request details in authentication
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // Set authentication in security context
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    logger.fine("Authentication set in security context for user: " + username);
                } else {
                    logger.warning("JWT token validation failed for username: " + username);
                }
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error validating JWT token", e);
            // FIXME: Consider better error handling/reporting for token validation failures
        }
    }
}