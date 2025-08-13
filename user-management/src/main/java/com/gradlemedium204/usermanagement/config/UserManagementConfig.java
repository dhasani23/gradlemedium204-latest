package com.gradlemedium204.usermanagement.config;

import com.gradlemedium204.usermanagement.security.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;

import java.util.logging.Logger;

/**
 * Configuration class for user management module settings and beans.
 * This class provides configuration for JWT token handling, 
 * asynchronous operations, and session management.
 */
@Configuration
public class UserManagementConfig {

    private static final Logger logger = Logger.getLogger(UserManagementConfig.class.getName());
    
    /**
     * JWT secret key used for token signing and verification.
     * This value should be kept secure and not exposed.
     */
    @Value("${jwt.secret:defaultSecretKey}")
    private String jwtSecret;
    
    /**
     * JWT token expiration time in seconds.
     * Default value is 3600 seconds (1 hour).
     */
    @Value("${jwt.expiration:3600}")
    private int jwtExpirationTime;
    
    /**
     * Configure JWT token utility bean.
     * This bean is used for JWT token generation, validation and parsing.
     * 
     * @return configured JWT token utility
     */
    @Bean
    public JwtTokenUtil jwtTokenUtil() {
        logger.info("Configuring JWT Token Utility with expiration time: " + jwtExpirationTime + " seconds");
        JwtTokenUtil jwtTokenUtil = new JwtTokenUtil();
        jwtTokenUtil.setJwtSecret(jwtSecret);
        jwtTokenUtil.setJwtExpirationTime(jwtExpirationTime);
        // TODO: Add support for token refresh capabilities
        return jwtTokenUtil;
    }
    
    /**
     * Configure task executor for asynchronous operations.
     * This executor is used for non-blocking operations like sending emails,
     * processing background tasks, and other async processes.
     * 
     * @return configured thread pool task executor
     */
    @Bean
    public TaskExecutor taskExecutor() {
        logger.info("Configuring Task Executor for async operations");
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("user-mgmt-async-");
        
        // Wait for tasks to complete on shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        
        // FIXME: Consider implementing a custom rejection policy for task overflow
        
        return executor;
    }
    
    /**
     * Configure session registry for session management.
     * This registry keeps track of all authenticated user sessions
     * and allows operations like forced logout and concurrent session control.
     * 
     * @return session registry implementation
     */
    @Bean
    public SessionRegistry sessionRegistry() {
        logger.info("Configuring Session Registry");
        
        // Using default implementation which stores sessions in memory
        // TODO: Consider implementing a more persistent session registry for production
        // that can survive application restarts
        
        return new SessionRegistryImpl();
    }
}