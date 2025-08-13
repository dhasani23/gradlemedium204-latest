package com.gradlemedium204.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import com.gradlemedium204.common.constants.DateTimeConstants;

/**
 * Utility class for date and time operations including formatting, parsing, and timezone conversions.
 * Provides common functionality for handling date and time values consistently across the application.
 *
 * @author gradlemedium204
 * @version 1.0
 */
public final class DateTimeUtil {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private DateTimeUtil() {
        throw new IllegalStateException("Utility class - do not instantiate");
    }
    
    /**
     * Returns the current date and time.
     *
     * @return The current LocalDateTime
     */
    public static LocalDateTime now() {
        return LocalDateTime.now();
    }
    
    /**
     * Formats a LocalDateTime object using the specified pattern.
     *
     * @param dateTime The LocalDateTime to format
     * @param pattern  The pattern to use for formatting
     * @return The formatted date string
     * @throws IllegalArgumentException if dateTime is null or pattern is null/empty
     */
    public static String formatDate(LocalDateTime dateTime, String pattern) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }
        
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or empty");
        }
        
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }
    
    /**
     * Parses a date string using the specified pattern to create a LocalDateTime object.
     *
     * @param dateString The date string to parse
     * @param pattern    The pattern to use for parsing
     * @return The parsed LocalDateTime
     * @throws IllegalArgumentException if dateString is null/empty or pattern is null/empty
     * @throws DateTimeParseException if the text cannot be parsed
     */
    public static LocalDateTime parseDate(String dateString, String pattern) {
        if (dateString == null || dateString.trim().isEmpty()) {
            throw new IllegalArgumentException("Date string cannot be null or empty");
        }
        
        if (pattern == null || pattern.trim().isEmpty()) {
            throw new IllegalArgumentException("Pattern cannot be null or empty");
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return LocalDateTime.parse(dateString, formatter);
    }
    
    /**
     * Validates if a date string matches the specified pattern.
     *
     * @param dateString The date string to validate
     * @param pattern    The pattern to validate against
     * @return true if the date string is valid according to the pattern, false otherwise
     */
    public static boolean isValidDate(String dateString, String pattern) {
        if (dateString == null || dateString.trim().isEmpty() || 
            pattern == null || pattern.trim().isEmpty()) {
            return false;
        }
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
            LocalDateTime.parse(dateString, formatter);
            return true;
        } catch (DateTimeParseException | IllegalArgumentException e) {
            return false;
        }
    }
    
    /**
     * Adds the specified number of days to the given LocalDateTime.
     *
     * @param dateTime The LocalDateTime to add days to
     * @param days     The number of days to add
     * @return A new LocalDateTime with the days added
     * @throws IllegalArgumentException if dateTime is null
     */
    public static LocalDateTime addDays(LocalDateTime dateTime, long days) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }
        
        return dateTime.plusDays(days);
    }
    
    /**
     * Formats a LocalDateTime using the ISO date format (yyyy-MM-dd).
     *
     * @param dateTime The LocalDateTime to format
     * @return The formatted date string
     * @throws IllegalArgumentException if dateTime is null
     */
    public static String formatIsoDate(LocalDateTime dateTime) {
        return formatDate(dateTime, DateTimeConstants.ISO_DATE_FORMAT);
    }
    
    /**
     * Formats a LocalDateTime using the ISO datetime format (yyyy-MM-dd'T'HH:mm:ss.SSS'Z').
     *
     * @param dateTime The LocalDateTime to format
     * @return The formatted datetime string
     * @throws IllegalArgumentException if dateTime is null
     */
    public static String formatIsoDateTime(LocalDateTime dateTime) {
        return formatDate(dateTime, DateTimeConstants.ISO_DATETIME_FORMAT);
    }
    
    /**
     * Formats a LocalDateTime using the display date format (MM/dd/yyyy).
     *
     * @param dateTime The LocalDateTime to format
     * @return The formatted date string
     * @throws IllegalArgumentException if dateTime is null
     */
    public static String formatDisplayDate(LocalDateTime dateTime) {
        return formatDate(dateTime, DateTimeConstants.DISPLAY_DATE_FORMAT);
    }
    
    /**
     * Formats a LocalDateTime using the display datetime format (MM/dd/yyyy HH:mm:ss).
     *
     * @param dateTime The LocalDateTime to format
     * @return The formatted datetime string
     * @throws IllegalArgumentException if dateTime is null
     */
    public static String formatDisplayDateTime(LocalDateTime dateTime) {
        return formatDate(dateTime, DateTimeConstants.DISPLAY_DATETIME_FORMAT);
    }
    
    /**
     * Calculates the number of days between two LocalDateTime objects.
     *
     * @param startDateTime The start date
     * @param endDateTime   The end date
     * @return The number of days between the two dates
     * @throws IllegalArgumentException if either startDateTime or endDateTime is null
     */
    public static long daysBetween(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        if (startDateTime == null || endDateTime == null) {
            throw new IllegalArgumentException("Start and end dates cannot be null");
        }
        
        return ChronoUnit.DAYS.between(startDateTime, endDateTime);
    }
    
    /**
     * Converts a LocalDateTime to the specified time zone.
     *
     * @param dateTime The LocalDateTime to convert
     * @param zoneId   The target time zone ID
     * @return The converted LocalDateTime
     * @throws IllegalArgumentException if dateTime is null or zoneId is null/empty
     * @throws java.time.DateTimeException if the zoneId is not recognized
     * 
     * TODO: Implement this method fully with proper zone handling
     */
    public static LocalDateTime convertToTimeZone(LocalDateTime dateTime, String zoneId) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }
        
        if (zoneId == null || zoneId.trim().isEmpty()) {
            throw new IllegalArgumentException("Zone ID cannot be null or empty");
        }
        
        // FIXME: This is a simplified implementation and doesn't fully account for all time zone conversion nuances
        return dateTime.atZone(ZoneId.systemDefault())
                      .withZoneSameInstant(ZoneId.of(zoneId))
                      .toLocalDateTime();
    }
    
    /**
     * Checks if the given LocalDateTime is in the past.
     *
     * @param dateTime The LocalDateTime to check
     * @return true if the dateTime is in the past, false otherwise
     * @throws IllegalArgumentException if dateTime is null
     */
    public static boolean isPast(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }
        
        return dateTime.isBefore(LocalDateTime.now());
    }
    
    /**
     * Checks if the given LocalDateTime is in the future.
     *
     * @param dateTime The LocalDateTime to check
     * @return true if the dateTime is in the future, false otherwise
     * @throws IllegalArgumentException if dateTime is null
     */
    public static boolean isFuture(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("DateTime cannot be null");
        }
        
        return dateTime.isAfter(LocalDateTime.now());
    }
}