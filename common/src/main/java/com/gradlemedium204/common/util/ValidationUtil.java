package com.gradlemedium204.common.util;

import com.gradlemedium204.common.dto.ValidationError;
import com.gradlemedium204.common.constants.ValidationConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Utility class providing validation methods for common validation patterns 
 * including email, phone numbers, passwords, and business rule validations.
 * 
 * This class contains stateless utility methods and should not be instantiated.
 */
public final class ValidationUtil {

    // Email pattern based on RFC 5322
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$");
    
    // Phone pattern supporting international formats with optional country code
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^\\+?[0-9]{1,3}?[-.\\s]?\\(?[0-9]{1,4}\\)?[-.\\s]?[0-9]{1,4}[-.\\s]?[0-9]{1,9}$");
    
    // Password pattern requiring minimum 8 characters, at least one uppercase, 
    // one lowercase, one number and one special character
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

    /**
     * Private constructor to prevent instantiation
     */
    private ValidationUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * Validates if the provided email string matches standard email format.
     *
     * @param email Email address to validate
     * @return true if email is valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = EMAIL_PATTERN.matcher(email);
        return matcher.matches();
    }

    /**
     * Validates if the provided phone string matches standard phone number format.
     * Supports various international formats.
     *
     * @param phone Phone number to validate
     * @return true if phone number is valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        
        // Remove common formatting characters before validation
        String cleanPhone = phone.replaceAll("[\\s()-]", "");
        Matcher matcher = PHONE_PATTERN.matcher(cleanPhone);
        return matcher.matches();
    }

    /**
     * Validates if the provided password meets strength requirements.
     * Password must be at least 8 characters long and contain at least:
     * - One uppercase letter
     * - One lowercase letter
     * - One digit
     * - One special character
     *
     * @param password Password to validate
     * @return true if password meets strength requirements, false otherwise
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = PASSWORD_PATTERN.matcher(password);
        return matcher.matches();
    }

    /**
     * Validates that the required field is not null or empty.
     * For String values, also checks if the string is not blank.
     * For Collection types, checks if the collection is not empty.
     *
     * @param value Field value to validate
     * @param fieldName Name of the field being validated
     * @return List of ValidationError objects (empty if validation passed)
     */
    public static List<ValidationError> validateRequired(Object value, String fieldName) {
        List<ValidationError> errors = new ArrayList<>();
        
        if (value == null) {
            errors.add(ValidationError.of(fieldName, null, fieldName + " is required"));
            return errors;
        }
        
        // Check for empty strings
        if (value instanceof String && ((String) value).trim().isEmpty()) {
            errors.add(ValidationError.of(fieldName, value, fieldName + " cannot be empty"));
        }
        
        // Check for empty collections
        if (value instanceof List && ((List<?>) value).isEmpty()) {
            errors.add(ValidationError.of(fieldName, value, fieldName + " cannot be empty"));
        }
        
        return errors;
    }

    /**
     * Validates that the string length is between specified minimum and maximum values.
     * If value is null, returns an empty list (use validateRequired for null checks).
     *
     * @param value String value to validate
     * @param fieldName Name of the field being validated
     * @param minLength Minimum allowed length (inclusive)
     * @param maxLength Maximum allowed length (inclusive)
     * @return List of ValidationError objects (empty if validation passed)
     */
    public static List<ValidationError> validateLength(String value, String fieldName, int minLength, int maxLength) {
        List<ValidationError> errors = new ArrayList<>();
        
        // Skip validation if value is null
        if (value == null) {
            return errors;
        }
        
        int length = value.length();
        
        // Check minimum length
        if (length < minLength) {
            errors.add(ValidationError.of(
                fieldName, 
                value, 
                fieldName + " must be at least " + minLength + " characters long"
            ));
        }
        
        // Check maximum length
        if (length > maxLength) {
            errors.add(ValidationError.of(
                fieldName, 
                value, 
                fieldName + " must not exceed " + maxLength + " characters"
            ));
        }
        
        return errors;
    }
    
    /**
     * TODO: Add validation methods for numeric ranges, dates, and custom business rules
     */
    
    /**
     * FIXME: The current phone validation pattern might allow some invalid formats
     * that look superficially correct but aren't actually valid numbers
     */
}