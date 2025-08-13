package com.gradlemedium204.usermanagement.service;

import com.gradlemedium204.usermanagement.dto.UserProfileDto;
import com.gradlemedium204.usermanagement.model.User;
import com.gradlemedium204.usermanagement.model.UserProfile;
import com.gradlemedium204.usermanagement.repository.UserProfileRepository;
import com.gradlemedium204.usermanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class managing user profile operations and updates.
 * This service handles user profile creation, retrieval, updates and
 * profile image management.
 */
@Service
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserRepository userRepository;
    
    @Value("${app.profile.images.path:uploads/profiles}")
    private String profileImagesPath;
    
    /**
     * Constructor for dependency injection
     *
     * @param userProfileRepository Repository for user profile operations
     * @param userRepository Repository for user operations
     */
    @Autowired
    public UserProfileService(UserProfileRepository userProfileRepository, UserRepository userRepository) {
        this.userProfileRepository = userProfileRepository;
        this.userRepository = userRepository;
    }
    
    /**
     * Creates a new user profile associated with a user ID
     *
     * @param userId ID of the user to associate with this profile
     * @param profileDto DTO containing profile information
     * @return The created UserProfile entity
     * @throws RuntimeException if the user doesn't exist or if the user already has a profile
     */
    @Transactional
    public UserProfile createProfile(Long userId, UserProfileDto profileDto) {
        // Find user by ID or throw exception
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
                
        // Check if profile already exists for this user
        if (userProfileRepository.existsByUserId(userId)) {
            throw new RuntimeException("Profile already exists for user with ID: " + userId);
        }
        
        // Create and populate new profile
        UserProfile profile = new UserProfile(user);
        updateProfileFields(profile, profileDto);
        
        // Save and return the new profile
        return userProfileRepository.save(profile);
    }
    
    /**
     * Retrieves a user profile by user ID
     *
     * @param userId ID of the user whose profile to retrieve
     * @return Optional containing the UserProfile if found
     */
    public Optional<UserProfile> getProfileByUserId(Long userId) {
        return userProfileRepository.findByUserId(userId);
    }
    
    /**
     * Updates an existing user profile
     *
     * @param userId ID of the user whose profile to update
     * @param profileDto DTO containing updated profile information
     * @return The updated UserProfile entity
     * @throws RuntimeException if the user or profile doesn't exist
     */
    @Transactional
    public UserProfile updateProfile(Long userId, UserProfileDto profileDto) {
        // Verify user exists
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found with ID: " + userId);
        }
        
        // Find profile or throw exception
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for user with ID: " + userId));
        
        // Update profile fields
        updateProfileFields(profile, profileDto);
        
        // Save and return the updated profile
        return userProfileRepository.save(profile);
    }
    
    /**
     * Deletes a user profile
     *
     * @param userId ID of the user whose profile to delete
     * @throws RuntimeException if the profile doesn't exist
     */
    @Transactional
    public void deleteProfile(Long userId) {
        // Find profile or throw exception
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for user with ID: " + userId));
        
        // Delete profile image if exists
        if (profile.getProfileImageUrl() != null) {
            // Extract filename from URL and try to delete the file
            try {
                String filename = profile.getProfileImageUrl().substring(
                        profile.getProfileImageUrl().lastIndexOf('/') + 1);
                Path imagePath = Paths.get(profileImagesPath, filename);
                Files.deleteIfExists(imagePath);
            } catch (IOException | SecurityException e) {
                // Log error but continue with profile deletion
                System.err.println("Failed to delete profile image: " + e.getMessage());
                // TODO: Replace with proper logging
            }
        }
        
        // Delete the profile
        userProfileRepository.delete(profile);
    }
    
    /**
     * Uploads and updates a user's profile image
     *
     * @param userId ID of the user whose profile image to update
     * @param imageFile MultipartFile containing the image data
     * @return URL string to the uploaded image
     * @throws RuntimeException if the user or profile doesn't exist or if file operations fail
     */
    @Transactional
    public String uploadProfileImage(Long userId, MultipartFile imageFile) {
        // Validate image file
        if (imageFile.isEmpty()) {
            throw new RuntimeException("Failed to upload profile image. File is empty.");
        }
        
        // Check file type
        String contentType = imageFile.getContentType();
        if (contentType == null || !(contentType.startsWith("image/"))) {
            throw new RuntimeException("Failed to upload profile image. Only image files are allowed.");
        }
        
        // Find profile or throw exception
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Profile not found for user with ID: " + userId));
        
        try {
            // Create directory if it doesn't exist
            File directory = new File(profileImagesPath);
            if (!directory.exists()) {
                if (!directory.mkdirs()) {
                    throw new RuntimeException("Failed to create directory for profile images.");
                }
            }
            
            // Generate unique filename to prevent overwriting
            String fileExtension = getFileExtension(imageFile.getOriginalFilename());
            String newFilename = generateUniqueFilename(fileExtension);
            
            // Save file to disk
            Path targetLocation = Paths.get(profileImagesPath, newFilename);
            Files.copy(imageFile.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            // Update profile with image URL
            String imageUrl = "/profiles/" + newFilename; // Relative URL for web access
            
            // Delete old image if exists
            if (profile.getProfileImageUrl() != null) {
                try {
                    String oldFilename = profile.getProfileImageUrl().substring(
                            profile.getProfileImageUrl().lastIndexOf('/') + 1);
                    Path oldImagePath = Paths.get(profileImagesPath, oldFilename);
                    Files.deleteIfExists(oldImagePath);
                } catch (Exception e) {
                    // Log error but continue with update
                    System.err.println("Failed to delete old profile image: " + e.getMessage());
                    // TODO: Replace with proper logging
                }
            }
            
            // Update profile and save
            profile.setProfileImageUrl(imageUrl);
            userProfileRepository.save(profile);
            
            return imageUrl;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload profile image: " + e.getMessage(), e);
        }
    }
    
    /**
     * Helper method to update profile fields from DTO
     *
     * @param profile The UserProfile entity to update
     * @param profileDto The DTO containing update data
     */
    private void updateProfileFields(UserProfile profile, UserProfileDto profileDto) {
        profile.setDateOfBirth(profileDto.getDateOfBirth());
        profile.setAddress(profileDto.getAddress());
        profile.setCity(profileDto.getCity());
        profile.setCountry(profileDto.getCountry());
        profile.setZipCode(profileDto.getZipCode());
        profile.setBio(profileDto.getBio());
        profile.setWebsite(profileDto.getWebsite());
        
        // Don't update profile image URL here - that's handled by the uploadProfileImage method
        // but preserve existing URL if present
        if (profile.getProfileImageUrl() == null && profileDto.getProfileImageUrl() != null) {
            profile.setProfileImageUrl(profileDto.getProfileImageUrl());
        }
    }
    
    /**
     * Extracts file extension from filename
     *
     * @param filename Original filename
     * @return File extension (with dot) or empty string if none
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty() || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }
    
    /**
     * Generates a unique filename for uploaded images
     *
     * @param fileExtension File extension including dot (e.g. ".jpg")
     * @return Unique filename with timestamp and UUID
     */
    private String generateUniqueFilename(String fileExtension) {
        // Format: timestamp_uuid.extension
        String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now());
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return timestamp + "_" + uuid + fileExtension;
    }
    
    // TODO: Add methods for batch profile operations
    
    // FIXME: Implement proper error handling and validation
    
    // FIXME: Add image resizing and optimization for profile pictures
}