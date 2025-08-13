package com.gradlemedium204.usermanagement.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * Utility class for JWT token operations including generation,
 * validation, and parsing of JWT tokens.
 */
@Component
public class JwtTokenUtil {
    
    private static final Logger logger = Logger.getLogger(JwtTokenUtil.class.getName());
    
    private String jwtSecret;
    private int jwtExpirationTime;
    
    /**
     * Set JWT secret key
     * 
     * @param jwtSecret the secret key to use for signing tokens
     */
    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }
    
    /**
     * Set JWT expiration time in seconds
     * 
     * @param jwtExpirationTime expiration time in seconds
     */
    public void setJwtExpirationTime(int jwtExpirationTime) {
        this.jwtExpirationTime = jwtExpirationTime;
    }

    /**
     * Extract username from JWT token
     * 
     * @param token JWT token
     * @return the username from token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract expiration date from JWT token
     * 
     * @param token JWT token
     * @return the expiration date
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract a specific claim from JWT token
     * 
     * @param token JWT token
     * @param claimsResolver function to extract a specific claim
     * @param <T> the type of the claim
     * @return the extracted claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extract all claims from JWT token
     * 
     * @param token JWT token
     * @return all claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token).getBody();
    }

    /**
     * Check if the token has expired
     * 
     * @param token JWT token
     * @return true if token is expired
     */
    private Boolean isTokenExpired(String token) {
        final Date expiration = extractExpiration(token);
        return expiration.before(new Date());
    }

    /**
     * Generate token for user
     * 
     * @param userDetails user details
     * @return JWT token
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        // Add custom claims as needed
        claims.put("roles", userDetails.getAuthorities());
        
        return createToken(claims, userDetails.getUsername());
    }

    /**
     * Create JWT token with claims and subject
     * 
     * @param claims token claims
     * @param subject token subject (typically username)
     * @return JWT token
     */
    private String createToken(Map<String, Object> claims, String subject) {
        logger.fine("Creating JWT token for user: " + subject);
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationTime * 1000);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }

    /**
     * Validate token against user details
     * 
     * @param token JWT token
     * @param userDetails user details
     * @return true if token is valid
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
    
    /**
     * Refresh an existing token if it's valid
     * 
     * @param token existing JWT token
     * @return new refreshed JWT token
     */
    public String refreshToken(String token) {
        logger.fine("Refreshing JWT token");
        
        // Extract existing claims to keep them in new token
        final Claims claims = extractAllClaims(token);
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationTime * 1000);
        
        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }
}