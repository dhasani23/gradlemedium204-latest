package com.gradlemedium204.common.constants;

/**
 * Date and time related constants including formats, patterns, and timezone information.
 * This class provides standardized date/time formats used across the application to ensure
 * consistent handling of date and time values.
 *
 * @author gradlemedium204
 * @version 1.0
 */
public final class DateTimeConstants {

    /**
     * Private constructor to prevent instantiation of this utility class.
     * This class is meant to be used for its constants only.
     */
    private DateTimeConstants() {
        throw new IllegalStateException("Utility class - do not instantiate");
    }
    
    /**
     * ISO 8601 date format pattern - yyyy-MM-dd
     * Used for standardized date representation in APIs and data exchange.
     */
    public static final String ISO_DATE_FORMAT = "yyyy-MM-dd";
    
    /**
     * ISO 8601 datetime format pattern - yyyy-MM-dd'T'HH:mm:ss.SSS'Z'
     * Used for standardized datetime representation with millisecond precision in UTC.
     */
    public static final String ISO_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    
    /**
     * User-friendly date format pattern - MM/dd/yyyy
     * Used for displaying dates in a more readable format to end users.
     */
    public static final String DISPLAY_DATE_FORMAT = "MM/dd/yyyy";
    
    /**
     * User-friendly datetime format pattern - MM/dd/yyyy HH:mm:ss
     * Used for displaying date and time in a more readable format to end users.
     */
    public static final String DISPLAY_DATETIME_FORMAT = "MM/dd/yyyy HH:mm:ss";
    
    /**
     * Default timezone for the application - UTC
     * This timezone is used as the system timezone for all server-side operations.
     */
    public static final String DEFAULT_TIMEZONE = "UTC";
    
    // Additional date/time related constants
    
    /**
     * Short date format pattern - MM/dd/yy
     * Used for displaying dates in a compact format with 2-digit year.
     * TODO: Consider regional variations based on application deployment locale.
     */
    public static final String SHORT_DATE_FORMAT = "MM/dd/yy";
    
    /**
     * Time only format pattern - HH:mm:ss
     * Used when only time component needs to be displayed.
     */
    public static final String TIME_FORMAT = "HH:mm:ss";
    
    /**
     * Short time format pattern - HH:mm
     * Used when only hours and minutes need to be displayed.
     */
    public static final String SHORT_TIME_FORMAT = "HH:mm";
    
    /**
     * Format for date with day name - EEEE, MMMM d, yyyy
     * Example: "Monday, January 1, 2023"
     * FIXME: Needs to be adapted for internationalization.
     */
    public static final String FULL_DATE_FORMAT = "EEEE, MMMM d, yyyy";
    
    /**
     * Number of milliseconds in a second.
     */
    public static final long MILLIS_PER_SECOND = 1000L;
    
    /**
     * Number of seconds in a minute.
     */
    public static final int SECONDS_PER_MINUTE = 60;
    
    /**
     * Number of minutes in an hour.
     */
    public static final int MINUTES_PER_HOUR = 60;
    
    /**
     * Number of hours in a day.
     */
    public static final int HOURS_PER_DAY = 24;
    
    /**
     * Number of milliseconds in a day.
     */
    public static final long MILLIS_PER_DAY = MILLIS_PER_SECOND * SECONDS_PER_MINUTE * 
                                             MINUTES_PER_HOUR * HOURS_PER_DAY;
}