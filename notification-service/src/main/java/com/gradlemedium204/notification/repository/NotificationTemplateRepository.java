package com.gradlemedium204.notification.repository;

import com.gradlemedium204.notification.entity.NotificationTemplate;
import com.gradlemedium204.notification.enums.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing notification templates with custom query methods
 * for template retrieval. This repository provides database access operations for
 * the {@link NotificationTemplate} entity.
 *
 * @since 1.0
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    /**
     * Find a template by its unique template ID.
     * Returns the most recent version of the template if multiple versions exist.
     *
     * @param templateId unique identifier of the template
     * @return an Optional containing the template if found, empty otherwise
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateId = :templateId " +
           "ORDER BY t.version DESC")
    Optional<NotificationTemplate> findByTemplateId(@Param("templateId") String templateId);

    /**
     * Find all active templates for a specific notification channel.
     * Useful for retrieving available templates when sending notifications through a particular channel.
     *
     * @param channel the notification channel (EMAIL, SMS, PUSH, etc.)
     * @param isActive filter by template active status
     * @return list of templates matching the criteria
     */
    List<NotificationTemplate> findByChannelAndIsActive(NotificationChannel channel, boolean isActive);

    /**
     * Find a specific version of a template by template ID and version number.
     *
     * @param templateId unique identifier of the template
     * @param version version number of the template
     * @return an Optional containing the template if found, empty otherwise
     */
    Optional<NotificationTemplate> findByTemplateIdAndVersion(String templateId, Integer version);

    /**
     * Find all templates that are active (or inactive) based on the isActive parameter.
     *
     * @param isActive filter by template active status
     * @return list of templates with the specified active status
     */
    List<NotificationTemplate> findByIsActive(boolean isActive);

    /**
     * Find templates by name containing the search text (case-insensitive).
     * Useful for template search functionality in admin interfaces.
     *
     * @param namePart part of the template name to search for
     * @return list of templates with names containing the search text
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :namePart, '%'))")
    List<NotificationTemplate> findByNameContainingIgnoreCase(@Param("namePart") String namePart);

    /**
     * Find all versions of a specific template ordered by version in descending order.
     *
     * @param templateId unique identifier of the template
     * @return list of all versions of the template, newest first
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateId = :templateId " +
           "ORDER BY t.version DESC")
    List<NotificationTemplate> findAllVersionsByTemplateId(@Param("templateId") String templateId);

    /**
     * Check if a template with the given ID exists.
     *
     * @param templateId unique identifier of the template
     * @return true if a template with the ID exists, false otherwise
     */
    boolean existsByTemplateId(String templateId);

    /**
     * Count the number of templates available for a specific channel.
     *
     * @param channel the notification channel
     * @return count of templates for the specified channel
     */
    long countByChannel(NotificationChannel channel);

    /**
     * TODO: Add method to find templates by multiple channels
     * This would allow retrieving templates that work across several channels
     */

    /**
     * FIXME: Optimize queries for large template collections
     * Current queries might not be efficient with large numbers of templates
     */
}