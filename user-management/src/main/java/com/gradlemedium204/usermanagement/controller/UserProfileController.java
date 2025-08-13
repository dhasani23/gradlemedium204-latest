package com.gradlemedium204.usermanagement.controller;

import com.gradlemedium204.usermanagement.dto.UserProfileDto;
import com.gradlemedium204.usermanagement.model.UserProfile;
import com.gradlemedium204.usermanagement.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

/**
 * REST controller handling user profile management endpoints.
 * This controller provides APIs for retrieving, updating, and deleting user profiles,
 * as well as uploading profile images.
 */
@RestController
@RequestMapping("/api/profiles")
public class UserProfileController {

    private final UserProfileService userProfileService;

    /**
     * Constructor for dependency injection
     *
     * @param userProfileService Service for user profile operations
     */
    @Autowired
    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    /**
     * Get user profile by user ID
     *
     * @param userId ID of the user whose profile to retrieve
     * @return ResponseEntity containing the UserProfileDto if found, or 404 if not found
     */
    @GetMapping("/{userId}")
    public ResponseEntity<UserProfileDto> getProfile(@PathVariable Long userId) {
        // Validate input
        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        // Get profile or return 404
        Optional<UserProfile> profileOpt = userProfileService.getProfileByUserId(userId);
        
        if (!profileOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        
        // Convert to DTO
        UserProfile profile = profileOpt.get();
        UserProfileDto profileDto = convertToDto(profile);
        
        return ResponseEntity.ok(profileDto);
    }

    /**
     * Update user profile
     *
     * @param userId ID of the user whose profile to update
     * @param profileDto DTO containing updated profile information
     * @return ResponseEntity containing the updated UserProfileDto, or an error response
     */
    @PutMapping("/{userId}")
    public ResponseEntity<UserProfileDto> updateProfile(@PathVariable Long userId, @RequestBody UserProfileDto profileDto) {
        // Validate input
        if (userId == null || userId <= 0 || profileDto == null) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            // Update profile
            UserProfile updatedProfile = userProfileService.updateProfile(userId, profileDto);
            
            // Convert to DTO and return
            UserProfileDto updatedDto = convertToDto(updatedProfile);
            return ResponseEntity.ok(updatedDto);
        } catch (RuntimeException e) {
            // Handle different exceptions appropriately
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            } else {
                // TODO: Add proper logging of the exception
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
    }

    /**
     * Upload profile image for a user
     *
     * @param userId ID of the user whose profile image to update
     * @param imageFile MultipartFile containing the image data
     * @return ResponseEntity containing the URL to the uploaded image, or an error response
     */
    @PostMapping(value = "/{userId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadProfileImage(@PathVariable Long userId, 
                                                    @RequestParam("file") MultipartFile imageFile) {
        // Validate input
        if (userId == null || userId <= 0 || imageFile == null || imageFile.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            // Upload image and get URL
            String imageUrl = userProfileService.uploadProfileImage(userId, imageFile);
            return ResponseEntity.ok(imageUrl);
        } catch (RuntimeException e) {
            // Handle different exceptions appropriately
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            } else if (e.getMessage().contains("Only image files are allowed")) {
                return ResponseEntity
                        .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                        .body("Only image files are allowed");
            } else {
                // TODO: Add proper logging of the exception
                return ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Failed to upload profile image: " + e.getMessage());
            }
        }
    }

    /**
     * Delete user profile
     *
     * @param userId ID of the user whose profile to delete
     * @return ResponseEntity with no content if successful, or an error response
     */
    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long userId) {
        // Validate input
        if (userId == null || userId <= 0) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            // Delete profile
            userProfileService.deleteProfile(userId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            // Handle different exceptions appropriately
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            } else {
                // TODO: Add proper logging of the exception
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
    }
    
    /**
     * Helper method to convert UserProfile entity to UserProfileDto
     *
     * @param profile UserProfile entity to convert
     * @return UserProfileDto containing profile information
     */
    private UserProfileDto convertToDto(UserProfile profile) {
        UserProfileDto dto = new UserProfileDto();
        dto.setDateOfBirth(profile.getDateOfBirth());
        dto.setAddress(profile.getAddress());
        dto.setCity(profile.getCity());
        dto.setCountry(profile.getCountry());
        dto.setZipCode(profile.getZipCode());
        dto.setProfileImageUrl(profile.getProfileImageUrl());
        dto.setBio(profile.getBio());
        dto.setWebsite(profile.getWebsite());
        
        return dto;
    }
    
    // TODO: Add endpoint for creating a new profile if one doesn't exist
    
    // TODO: Add validation for input fields with proper error responses
    
    // FIXME: Implement proper exception handling with custom exceptions
    
    // FIXME: Consider adding content negotiation for different response formats
}