package com.gradlemedium204.usermanagement.service;

import com.gradlemedium204.usermanagement.dto.UserPreferencesDto;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.model.UserPreferences;
import com.gradlemedium204.usermanagement.repository.UserPreferencesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service managing user preferences and settings.
 * This service provides methods to create, retrieve, update and reset user preferences.
 */
@Service
public class UserPreferencesService {

    private final UserPreferencesRepository userPreferencesRepository;

    @Autowired
    public UserPreferencesService(UserPreferencesRepository userPreferencesRepository) {
        this.userPreferencesRepository = userPreferencesRepository;
    }

    /**
     * Creates default preferences for a new user.
     * Sets up standard defaults for language, timezone, notifications and theme.
     *
     * @param user the user to create preferences for
     * @return the newly created UserPreferences
     */
    @Transactional
    public UserPreferences createDefaultPreferences(User user) {
        // Check if preferences already exist for this user
        Optional<UserPreferences> existingPreferences = userPreferencesRepository.findByUserId(user.getId());
        if (existingPreferences.isPresent()) {
            // Preferences already exist - return existing
            return existingPreferences.get();
        }

        // Create default preferences
        UserPreferences preferences = new UserPreferences();
        preferences.setUser(user);
        
        // Set default values
        preferences.setLanguage("en");  // Default to English
        preferences.setTimezone("UTC"); // Default to UTC timezone
        preferences.setEmailNotifications(true);
        preferences.setSmsNotifications(false);
        preferences.setPushNotifications(true);
        preferences.setTheme("light");  // Default to light theme
        
        // Save and return the new preferences
        return userPreferencesRepository.save(preferences);
    }

    /**
     * Gets preferences for a user by their ID.
     *
     * @param userId the ID of the user
     * @return an Optional containing UserPreferences if found, empty otherwise
     */
    public Optional<UserPreferences> getPreferencesByUserId(Long userId) {
        return userPreferencesRepository.findByUserId(userId);
    }

    /**
     * Updates user preferences based on a DTO.
     * If the user doesn't have preferences yet, creates default ones first.
     *
     * @param userId the ID of the user whose preferences to update
     * @param preferencesDto the DTO containing new preference values
     * @return the updated UserPreferences
     * @throws IllegalArgumentException if the user doesn't exist
     */
    @Transactional
    public UserPreferences updatePreferences(Long userId, UserPreferencesDto preferencesDto) {
        UserPreferences preferences = userPreferencesRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("User preferences not found for user ID: " + userId));

        // Update the preferences with values from the DTO
        if (preferencesDto.getLanguage() != null) {
            preferences.setLanguage(preferencesDto.getLanguage());
        }
        
        if (preferencesDto.getTimezone() != null) {
            preferences.setTimezone(preferencesDto.getTimezone());
        }
        
        preferences.setEmailNotifications(preferencesDto.isEmailNotifications());
        preferences.setSmsNotifications(preferencesDto.isSmsNotifications());
        preferences.setPushNotifications(preferencesDto.isPushNotifications());
        
        if (preferencesDto.getTheme() != null) {
            preferences.setTheme(preferencesDto.getTheme());
        }

        // Save and return the updated preferences
        return userPreferencesRepository.save(preferences);
    }

    /**
     * Resets user preferences to default values.
     * 
     * @param userId the ID of the user whose preferences to reset
     * @return the reset UserPreferences
     * @throws IllegalArgumentException if the user doesn't exist
     */
    @Transactional
    public UserPreferences resetToDefaults(Long userId) {
        UserPreferences preferences = userPreferencesRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalArgumentException("User preferences not found for user ID: " + userId));
        
        // Reset to default values
        preferences.setLanguage("en");
        preferences.setTimezone("UTC");
        preferences.setEmailNotifications(true);
        preferences.setSmsNotifications(false);
        preferences.setPushNotifications(true);
        preferences.setTheme("light");
        
        // TODO: Consider making default values configurable through application properties
        
        // Save and return the reset preferences
        return userPreferencesRepository.save(preferences);
    }
    
    /**
     * Checks if a user has preferences set up.
     * 
     * @param userId the ID of the user to check
     * @return true if preferences exist, false otherwise
     */
    public boolean hasPreferences(Long userId) {
        return userPreferencesRepository.existsByUserId(userId);
    }
    
    // FIXME: Handle potential concurrency issues with preference updates
    // Currently multiple simultaneous updates could overwrite each other
}