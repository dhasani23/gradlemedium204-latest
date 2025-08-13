package com.gradlemedium204.notification.repository;

import com.gradlemedium204.notification.entity.NotificationRetry;
import com.gradlemedium204.notification.enums.RetryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for managing notification retry records with status and timing based queries.
 * This repository provides methods to find notification retries that are ready for processing
 * based on their status and scheduled time.
 */
@Repository
public interface NotificationRetryRepository extends JpaRepository<NotificationRetry, Long> {

    /**
     * Find all notification retries with a specific status and scheduled for processing
     * before a specific time.
     * 
     * This method is typically used by the notification retry scheduler to find all retries
     * that are ready to be processed based on their next attempt time.
     *
     * @param retryStatus The status of retries to find (typically SCHEDULED)
     * @param time The cutoff time - all retries scheduled before this time will be returned
     * @return List of NotificationRetry entities that match the criteria
     */
    List<NotificationRetry> findByRetryStatusAndNextAttemptTimeBefore(RetryStatus retryStatus, LocalDateTime time);
    
    /**
     * Find all notification retries by their notification ID.
     * Useful for tracking the retry history of a specific notification.
     *
     * @param notificationId The unique identifier of the notification
     * @return List of NotificationRetry entities for the given notification ID
     */
    List<NotificationRetry> findByNotificationId(String notificationId);
    
    /**
     * Find all notification retries that have a specific status.
     * This can be used to gather metrics or manage retries in a particular state.
     *
     * @param retryStatus The status to filter by
     * @return List of NotificationRetry entities with the specified status
     */
    List<NotificationRetry> findByRetryStatus(RetryStatus retryStatus);
    
    /**
     * Find retries that have exceeded a specific retry count.
     * This can be used to identify notifications that are experiencing persistent delivery issues.
     *
     * @param retryCount The minimum retry count to filter by
     * @return List of NotificationRetry entities that have been retried at least the specified number of times
     */
    @Query("SELECT nr FROM NotificationRetry nr WHERE nr.retryCount >= :retryCount")
    List<NotificationRetry> findByRetryCountGreaterThanEqual(@Param("retryCount") Integer retryCount);
    
    /**
     * Find retries created between a start and end time range.
     * Useful for auditing and reporting purposes.
     *
     * @param startTime The start of the time range
     * @param endTime The end of the time range
     * @return List of NotificationRetry entities created within the specified time range
     */
    List<NotificationRetry> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * Count the number of retries in a specific status.
     * This method is useful for monitoring and alerting on retry queue size.
     *
     * @param retryStatus The status to count
     * @return The number of retries with the specified status
     */
    long countByRetryStatus(RetryStatus retryStatus);
    
    /**
     * Delete all retries that have been in a final state for longer than a specific time.
     * This helps with database cleanup of retries that no longer need to be tracked.
     *
     * @param status One of the final statuses (SUCCEEDED, EXHAUSTED, or CANCELLED)
     * @param olderThan Threshold time - retries with last attempt before this will be deleted
     * @return The number of records deleted
     */
    @Query("DELETE FROM NotificationRetry nr WHERE nr.retryStatus = :status AND nr.lastAttemptAt < :olderThan")
    int deleteByRetryStatusAndLastAttemptAtBefore(@Param("status") RetryStatus status, @Param("olderThan") LocalDateTime olderThan);
    
    // TODO: Add method to find retries that have been stuck in IN_PROGRESS state for too long
    
    // FIXME: Consider adding batch processing methods to handle large volumes of retries efficiently
}