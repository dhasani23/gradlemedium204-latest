package com.gradlemedium204.notification.repository;

import com.gradlemedium204.notification.entity.NotificationPreference;
import com.gradlemedium204.notification.enums.NotificationChannel;
import com.gradlemedium204.notification.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing user notification preferences with user-specific 
 * query methods. This repository provides database access operations for
 * the {@link NotificationPreference} entity.
 *
 * @since 1.0
 */
@Repository
public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {
    
    /**
     * Find all notification preferences for a specific user.
     * 
     * @param userId the ID of the user whose preferences to retrieve
     * @return list of notification preferences for the specified user
     */
    List<NotificationPreference> findByUserId(String userId);
    
    /**
     * Find a specific notification preference by user ID and notification type.
     * 
     * @param userId the ID of the user
     * @param notificationType the type of notification
     * @return an Optional containing the preference if found, empty otherwise
     */
    Optional<NotificationPreference> findByUserIdAndNotificationType(String userId, NotificationType notificationType);
    
    /**
     * Find all enabled notification preferences for a specific user.
     * 
     * @param userId the ID of the user
     * @param isEnabled whether the preferences are enabled
     * @return list of enabled notification preferences for the user
     */
    List<NotificationPreference> findByUserIdAndIsEnabled(String userId, boolean isEnabled);
    
    /**
     * Check if a user has any notification preferences defined.
     * 
     * @param userId the ID of the user
     * @return true if the user has any preferences, false otherwise
     */
    boolean existsByUserId(String userId);
    
    /**
     * Find all notification preferences for a specific notification type.
     * 
     * @param notificationType the type of notification
     * @return list of notification preferences for the specified type
     */
    List<NotificationPreference> findByNotificationType(NotificationType notificationType);
    
    /**
     * Delete all notification preferences for a specific user.
     * 
     * @param userId the ID of the user whose preferences to delete
     */
    void deleteByUserId(String userId);
    
    /**
     * Find users who have enabled a specific notification type.
     * This is useful for batch processing notifications.
     * 
     * @param notificationType the type of notification
     * @param isEnabled whether the preference is enabled
     * @return list of user IDs with the specified preference enabled
     */
    @Query("SELECT np.userId FROM NotificationPreference np WHERE np.notificationType = :notificationType AND np.isEnabled = :isEnabled")
    List<String> findUserIdsByNotificationTypeAndIsEnabled(
            @Param("notificationType") NotificationType notificationType,
            @Param("isEnabled") boolean isEnabled);
    
    /**
     * Count the number of enabled preferences for a specific notification type.
     * 
     * @param notificationType the type of notification
     * @return count of enabled preferences for the specified type
     */
    long countByNotificationTypeAndIsEnabled(NotificationType notificationType, boolean isEnabled);
    
    /**
     * TODO: Add method to find preferences by multiple notification types
     * This would allow batch processing of notifications across multiple types
     */
    
    /**
     * FIXME: Add method to efficiently query users with specific channel preferences
     * Currently, checking enabled channels requires deserialization of JSON data in application code
     */
}