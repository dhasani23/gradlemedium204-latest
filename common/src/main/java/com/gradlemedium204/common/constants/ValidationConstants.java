package com.gradlemedium204.common.constants;

/**
 * Constants for validation including regex patterns, length limits, and validation messages.
 * These constants are used across the application to ensure consistent validation rules.
 */
public final class ValidationConstants {

    /**
     * Regular expression pattern for email validation
     */
    public static final String EMAIL_PATTERN = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";
    
    /**
     * Regular expression pattern for phone number validation
     */
    public static final String PHONE_PATTERN = "^\\+?[0-9]{1,3}?[-.\\s]?\\(?[0-9]{1,4}\\)?[-.\\s]?[0-9]{1,4}[-.\\s]?[0-9]{1,9}$";
    
    /**
     * Minimum password length requirement
     */
    public static final int MIN_PASSWORD_LENGTH = 8;
    
    /**
     * Maximum length for name fields
     */
    public static final int MAX_NAME_LENGTH = 100;
    
    /**
     * Maximum length for description fields
     */
    public static final int MAX_DESCRIPTION_LENGTH = 2000;
    
    /**
     * Minimum username length
     */
    public static final int MIN_USERNAME_LENGTH = 3;
    
    /**
     * Maximum username length
     */
    public static final int MAX_USERNAME_LENGTH = 50;
    
    /**
     * Maximum password length
     */
    public static final int MAX_PASSWORD_LENGTH = 100;
    
    /**
     * Maximum email length
     */
    public static final int MAX_EMAIL_LENGTH = 255;
    
    /**
     * Maximum phone number length
     */
    public static final int MAX_PHONE_LENGTH = 20;

    /**
     * Private constructor to prevent instantiation
     */
    private ValidationConstants() {
        throw new IllegalStateException("Constants class");
    }
}