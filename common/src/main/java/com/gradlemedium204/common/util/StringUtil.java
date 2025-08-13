package com.gradlemedium204.common.util;

import java.util.Random;
import java.util.regex.Pattern;

/**
 * Utility class providing string manipulation methods including validation,
 * formatting, and encoding operations.
 * 
 * This class contains methods for common string operations like checking for null/empty strings,
 * string truncation, masking sensitive data, and generating random strings.
 */
public final class StringUtil {
    
    // Constants for random string generation
    private static final String ALPHANUMERIC_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final Random RANDOM = new Random();
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private StringUtil() {
        throw new UnsupportedOperationException("StringUtil is a utility class and should not be instantiated");
    }
    
    /**
     * Checks if the provided string is null or empty.
     *
     * @param str the string to check
     * @return true if the string is null or empty, false otherwise
     */
    public static boolean isNullOrEmpty(String str) {
        return str == null || str.isEmpty();
    }
    
    /**
     * Checks if the provided string is not null and not empty.
     *
     * @param str the string to check
     * @return true if the string is not null and not empty, false otherwise
     */
    public static boolean isNotEmpty(String str) {
        return !isNullOrEmpty(str);
    }
    
    /**
     * Truncates the provided string to the specified maximum length.
     * If the string is shorter than the maximum length, returns the original string.
     * If the string is null, returns null.
     *
     * @param str the string to truncate
     * @param maxLength the maximum length of the returned string
     * @return the truncated string or null if the input was null
     * @throws IllegalArgumentException if maxLength is negative
     */
    public static String truncate(String str, int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("Maximum length cannot be negative");
        }
        
        if (str == null) {
            return null;
        }
        
        return str.length() <= maxLength ? str : str.substring(0, maxLength);
    }
    
    /**
     * Masks a string by replacing characters with asterisks (*), 
     * showing only specified number of characters at the beginning and end.
     * 
     * Example: mask("1234567890", 2, 2) returns "12******90"
     *
     * @param str the string to mask
     * @param startVisible number of characters to show at the beginning
     * @param endVisible number of characters to show at the end
     * @return the masked string or null if the input was null
     * @throws IllegalArgumentException if startVisible or endVisible is negative,
     *         or if their sum exceeds the length of the string
     */
    public static String mask(String str, int startVisible, int endVisible) {
        if (str == null) {
            return null;
        }
        
        if (startVisible < 0 || endVisible < 0) {
            throw new IllegalArgumentException("startVisible and endVisible must be non-negative");
        }
        
        int length = str.length();
        
        if (startVisible + endVisible > length) {
            throw new IllegalArgumentException(
                "Sum of startVisible and endVisible cannot exceed the string length");
        }
        
        // Handle special case of very short string or full visibility
        if (startVisible + endVisible == length) {
            return str;
        }
        
        StringBuilder masked = new StringBuilder();
        
        // Add visible start characters
        if (startVisible > 0) {
            masked.append(str.substring(0, startVisible));
        }
        
        // Add mask characters
        int maskLength = length - startVisible - endVisible;
        for (int i = 0; i < maskLength; i++) {
            masked.append('*');
        }
        
        // Add visible end characters
        if (endVisible > 0) {
            masked.append(str.substring(length - endVisible));
        }
        
        return masked.toString();
    }
    
    /**
     * Generates a random alphanumeric string of the specified length.
     *
     * @param length the length of the random string to generate
     * @return the random string
     * @throws IllegalArgumentException if length is negative
     */
    public static String generateRandomString(int length) {
        if (length < 0) {
            throw new IllegalArgumentException("Length cannot be negative");
        }
        
        // FIXME: Consider using SecureRandom for cryptographic purposes
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomIndex = RANDOM.nextInt(ALPHANUMERIC_CHARS.length());
            sb.append(ALPHANUMERIC_CHARS.charAt(randomIndex));
        }
        
        return sb.toString();
    }
    
    // TODO: Add methods for additional string operations like:
    // - capitalization utilities
    // - trimming with null safety
    // - padding/alignment methods
    // - special character handling
}