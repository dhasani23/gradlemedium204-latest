package com.gradlemedium204.usermanagement.controller;

import com.gradlemedium204.usermanagement.dto.UserPreferencesDto;
import com.gradlemedium204.usermanagement.model.UserPreferences;
import com.gradlemedium204.usermanagement.service.UserPreferencesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.logging.Logger;

/**
 * REST controller handling user preferences and settings endpoints.
 * This controller provides APIs for retrieving, updating, and resetting user preferences.
 */
@RestController
@RequestMapping("/api/users")
public class UserPreferencesController {

    private static final Logger logger = Logger.getLogger(UserPreferencesController.class.getName());
    
    private final UserPreferencesService userPreferencesService;

    /**
     * Constructor for dependency injection.
     *
     * @param userPreferencesService Service for preferences operations
     */
    @Autowired
    public UserPreferencesController(UserPreferencesService userPreferencesService) {
        this.userPreferencesService = userPreferencesService;
    }

    /**
     * Gets user preferences by user ID.
     * 
     * @param userId The ID of the user
     * @return ResponseEntity containing user preferences or appropriate error response
     */
    @GetMapping("/{userId}/preferences")
    public ResponseEntity<UserPreferencesDto> getPreferences(@PathVariable Long userId) {
        logger.info("Fetching preferences for user ID: " + userId);
        
        try {
            Optional<UserPreferences> preferencesOptional = userPreferencesService.getPreferencesByUserId(userId);
            
            if (preferencesOptional.isPresent()) {
                UserPreferences preferences = preferencesOptional.get();
                UserPreferencesDto preferencesDto = convertToDto(preferences);
                return ResponseEntity.ok(preferencesDto);
            } else {
                logger.warning("No preferences found for user ID: " + userId);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.severe("Error fetching preferences for user ID " + userId + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates user preferences.
     *
     * @param userId The ID of the user
     * @param preferencesDto The new preference values
     * @return ResponseEntity containing updated preferences or appropriate error response
     */
    @PutMapping("/{userId}/preferences")
    public ResponseEntity<UserPreferencesDto> updatePreferences(
            @PathVariable Long userId, 
            @RequestBody UserPreferencesDto preferencesDto) {
        
        logger.info("Updating preferences for user ID: " + userId);
        
        try {
            // Validate input
            if (preferencesDto == null) {
                return ResponseEntity.badRequest().build();
            }
            
            // Check for missing required fields
            if (preferencesDto.getLanguage() == null || preferencesDto.getTimezone() == null) {
                logger.warning("Missing required preferences fields for user ID: " + userId);
                return ResponseEntity.badRequest().build();
            }
            
            // Update preferences
            UserPreferences updatedPreferences = userPreferencesService.updatePreferences(userId, preferencesDto);
            UserPreferencesDto updatedDto = convertToDto(updatedPreferences);
            
            return ResponseEntity.ok(updatedDto);
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid request for user ID " + userId + ": " + e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.severe("Error updating preferences for user ID " + userId + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Resets user preferences to default values.
     *
     * @param userId The ID of the user
     * @return ResponseEntity containing reset preferences or appropriate error response
     */
    @PostMapping("/{userId}/preferences/reset")
    public ResponseEntity<UserPreferencesDto> resetPreferences(@PathVariable Long userId) {
        logger.info("Resetting preferences for user ID: " + userId);
        
        try {
            // Check if user has preferences
            if (!userPreferencesService.hasPreferences(userId)) {
                logger.warning("No preferences found to reset for user ID: " + userId);
                return ResponseEntity.notFound().build();
            }
            
            // Reset preferences
            UserPreferences resetPreferences = userPreferencesService.resetToDefaults(userId);
            UserPreferencesDto resetDto = convertToDto(resetPreferences);
            
            return ResponseEntity.ok(resetDto);
        } catch (IllegalArgumentException e) {
            logger.warning("Invalid request for user ID " + userId + ": " + e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.severe("Error resetting preferences for user ID " + userId + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Converts UserPreferences model to UserPreferencesDto.
     * 
     * @param preferences The UserPreferences model object
     * @return The corresponding UserPreferencesDto
     */
    private UserPreferencesDto convertToDto(UserPreferences preferences) {
        UserPreferencesDto dto = new UserPreferencesDto();
        
        dto.setLanguage(preferences.getLanguage());
        dto.setTimezone(preferences.getTimezone());
        dto.setEmailNotifications(preferences.isEmailNotifications());
        dto.setSmsNotifications(preferences.isSmsNotifications());
        dto.setPushNotifications(preferences.isPushNotifications());
        dto.setTheme(preferences.getTheme());
        
        return dto;
    }
    
    // TODO: Add partial update endpoint (PATCH) for updating individual preference settings
    
    // TODO: Add validation for theme, language, and timezone values against a list of supported options
    
    // FIXME: Implement proper error handling with custom exceptions and error responses
    // The current implementation uses generic exceptions which doesn't provide detailed error information
    
    // FIXME: Add authentication and authorization checks to ensure users can only access their own preferences
    // Currently there is no security check to verify the requesting user has access to the requested preferences
}