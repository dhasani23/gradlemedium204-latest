package com.gradlemedium204.usermanagement.config;

import com.gradlemedium204.usermanagement.security.JwtAuthenticationFilter;
import com.gradlemedium204.usermanagement.security.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.logging.Logger;

/**
 * Spring Security configuration for user authentication and authorization.
 * This class defines security settings, authentication providers, password encoding,
 * request authorization rules, and security filters for the application.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
    securedEnabled = true,
    jsr250Enabled = true,
    prePostEnabled = true
)
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    
    private static final Logger logger = Logger.getLogger(SecurityConfig.class.getName());
    
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    /**
     * Constructor for SecurityConfig with required dependencies.
     *
     * @param userDetailsService Custom user details service for authentication
     * @param jwtAuthenticationFilter JWT authentication filter
     */
    @Autowired
    public SecurityConfig(UserDetailsServiceImpl userDetailsService, 
                          JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        logger.info("Initializing Security Configuration");
    }
    
    /**
     * Configure password encoder bean.
     * Uses BCrypt hashing algorithm with default strength (10).
     *
     * @return the password encoder to use for encoding and matching passwords
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        logger.fine("Creating password encoder bean");
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Configure authentication manager bean.
     * This is required for injecting the authentication manager elsewhere in the application.
     *
     * @return the configured authentication manager
     * @throws Exception if an error occurs during authentication manager creation
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        logger.fine("Creating authentication manager bean");
        return super.authenticationManagerBean();
    }
    
    /**
     * Configure HTTP security settings.
     * Defines request authorization rules, CSRF protection, session management, etc.
     *
     * @param http the http security object to configure
     * @throws Exception if an error occurs during configuration
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        logger.fine("Configuring HTTP Security");
        
        http
            // Disable CSRF for REST API
            .csrf().disable()
            
            // Session management - use stateless session
            .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
            
            // Request authorization rules
            .authorizeRequests()
                // Public endpoints
                .antMatchers("/api/auth/**").permitAll()
                .antMatchers("/api/public/**").permitAll()
                .antMatchers("/h2-console/**").permitAll() // H2 console (for development)
                
                // Protected endpoints
                .antMatchers("/api/admin/**").hasRole("ADMIN")
                .antMatchers("/api/users/profile").authenticated()
                .antMatchers("/api/users/**").hasAnyRole("ADMIN", "USER_MANAGER")
                
                // All other requests need authentication
                .anyRequest().authenticated();
        
        // Allow frames for H2 console (for development only)
        // TODO: Remove this in production
        http.headers().frameOptions().sameOrigin();
        
        // Add JWT authentication filter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        logger.info("HTTP Security configuration completed");
    }
    
    /**
     * Configure authentication manager builder.
     * Sets up the authentication provider with our custom UserDetailsService and password encoder.
     *
     * @param auth the authentication manager builder to configure
     * @throws Exception if an error occurs during configuration
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        logger.fine("Configuring AuthenticationManagerBuilder");
        
        auth
            .userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder());
        
        // FIXME: Consider adding additional authentication providers (LDAP, OAuth, etc.)
        
        logger.info("Authentication manager builder configuration completed");
    }
}