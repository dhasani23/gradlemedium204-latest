package com.gradlemedium204.notification.repository;

import com.gradlemedium204.notification.entity.NotificationHistory;
import com.gradlemedium204.notification.enums.NotificationChannel;
import com.gradlemedium204.notification.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for managing notification history records with query methods 
 * for tracking and reporting. This repository provides methods for retrieving
 * notification history based on various criteria such as recipient, status,
 * channel, and date ranges.
 * 
 * @since 1.0
 */
@Repository
public interface NotificationHistoryRepository extends JpaRepository<NotificationHistory, Long> {
    
    /**
     * Find all notification history records for a specific recipient.
     * 
     * @param recipientId The ID of the recipient
     * @return List of notification history records for the recipient
     */
    List<NotificationHistory> findByRecipientId(String recipientId);
    
    /**
     * Find all notification history records with a specific status.
     * 
     * @param status The notification status to filter by
     * @return List of notification history records matching the status
     */
    List<NotificationHistory> findByStatus(NotificationStatus status);
    
    /**
     * Find all notification history records by channel and status.
     * 
     * @param channel The notification channel to filter by
     * @param status The notification status to filter by
     * @return List of notification history records matching both channel and status
     */
    List<NotificationHistory> findByChannelAndStatus(NotificationChannel channel, NotificationStatus status);
    
    /**
     * Find all notification history records created within a specific date range.
     * 
     * @param startDate The start date and time (inclusive)
     * @param endDate The end date and time (inclusive)
     * @return List of notification history records created within the date range
     */
    List<NotificationHistory> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Count notification history records with a specific status created after a specified date.
     * 
     * @param status The notification status to filter by
     * @param date The date threshold
     * @return Count of matching notification history records
     */
    Long countByStatusAndCreatedAtAfter(NotificationStatus status, LocalDateTime date);
    
    /**
     * Find notification history records for a specific recipient and status.
     * 
     * @param recipientId The ID of the recipient
     * @param status The notification status to filter by
     * @return List of notification history records matching the criteria
     */
    List<NotificationHistory> findByRecipientIdAndStatus(String recipientId, NotificationStatus status);
    
    /**
     * Find notification history records for a specific recipient and channel.
     * 
     * @param recipientId The ID of the recipient
     * @param channel The notification channel to filter by
     * @return List of notification history records matching the criteria
     */
    List<NotificationHistory> findByRecipientIdAndChannel(String recipientId, NotificationChannel channel);
    
    /**
     * Find the most recent notification history record for a specific recipient.
     * 
     * @param recipientId The ID of the recipient
     * @return The most recent notification history record
     */
    @Query("SELECT nh FROM NotificationHistory nh WHERE nh.recipientId = :recipientId ORDER BY nh.createdAt DESC")
    List<NotificationHistory> findLatestByRecipientId(@Param("recipientId") String recipientId);
    
    /**
     * Count failed notifications by channel within a specific date range.
     * 
     * @param channel The notification channel
     * @param status The notification status (typically FAILED)
     * @param startDate The start date
     * @param endDate The end date
     * @return Count of failed notifications
     */
    @Query("SELECT COUNT(nh) FROM NotificationHistory nh WHERE nh.channel = :channel AND nh.status = :status AND nh.createdAt BETWEEN :startDate AND :endDate")
    Long countByChannelAndStatusAndDateRange(
            @Param("channel") NotificationChannel channel,
            @Param("status") NotificationStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find notification history records with delivery confirmation (either DELIVERED or FAILED)
     * 
     * @param startDate The start date for the search range
     * @param endDate The end date for the search range
     * @return List of notification history records with delivery confirmation
     */
    @Query("SELECT nh FROM NotificationHistory nh WHERE (nh.status = 'DELIVERED' OR nh.status = 'FAILED') AND nh.createdAt BETWEEN :startDate AND :endDate")
    List<NotificationHistory> findWithDeliveryConfirmationInDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate);
    
    // TODO: Add methods for advanced analytics and reporting
    
    // FIXME: Consider adding pagination support for large result sets
}