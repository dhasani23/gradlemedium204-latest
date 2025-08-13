package com.gradlemedium204.notification.dto;

import com.gradlemedium204.notification.enums.NotificationChannel;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Specialized data transfer object for SMS notification requests with SMS-specific fields.
 * This class extends the base NotificationRequest class to provide additional
 * functionality and properties specific to SMS notifications.
 *
 * @author gradlemedium204-notification-service
 * @version 1.0
 */
public class SmsNotificationRequest extends NotificationRequest {

    // Regular expression for validating international phone numbers with country code
    private static final Pattern INTL_PHONE_PATTERN = Pattern.compile("^\\+[1-9]{1}[0-9]{0,2}[0-9]{4,14}$");

    // Maximum message parts for a standard SMS
    private static final int MAX_SMS_LENGTH = 160;
    // Maximum message parts for a Unicode SMS
    private static final int MAX_UNICODE_SMS_LENGTH = 70;
    
    // SMS-specific fields
    private String fromNumber;          // Sender phone number or short code
    private String countryCode;         // Country code for international SMS
    private String messageType;         // Type of SMS message (promotional, transactional, etc.)
    private boolean deliveryReceiptRequested; // Flag to request delivery receipt
    private Integer validityPeriod;     // Message validity period in minutes

    /**
     * Default constructor - sets the channel to SMS by default
     */
    public SmsNotificationRequest() {
        super();
        setChannel(NotificationChannel.SMS);
    }
    
    /**
     * Formats the phone number according to international standards.
     * Ensures the phone number is correctly formatted with country code.
     *
     * @return Properly formatted international phone number
     */
    public String formatPhoneNumber() {
        // If recipient phone is missing, cannot format
        if (getRecipientPhone() == null || getRecipientPhone().trim().isEmpty()) {
            return null;
        }
        
        String phone = getRecipientPhone().trim();
        
        // Check if phone already has a country code (starts with +)
        if (phone.startsWith("+")) {
            return phone;
        }
        
        // If country code is provided, use it to format the number
        if (countryCode != null && !countryCode.trim().isEmpty()) {
            String cc = countryCode.trim();
            
            // Ensure country code format starts with +
            if (!cc.startsWith("+")) {
                cc = "+" + cc;
            }
            
            // Remove any leading zeros from the phone number
            while (phone.startsWith("0")) {
                phone = phone.substring(1);
            }
            
            return cc + phone;
        }
        
        // Cannot format without country code
        return getRecipientPhone();
    }
    
    /**
     * Calculate the number of SMS parts required for the message.
     * SMS messages longer than standard length are split into multiple parts.
     *
     * @return The number of SMS parts required for the message
     */
    public int calculateMessageParts() {
        String content = getContent();
        
        // If content is null or empty, return 0
        if (content == null || content.isEmpty()) {
            return 0;
        }
        
        // Check if the message contains any non-GSM characters
        boolean containsUnicode = containsNonGsmCharacters(content);
        
        // Calculate message parts based on character encoding
        int maxLength = containsUnicode ? MAX_UNICODE_SMS_LENGTH : MAX_SMS_LENGTH;
        
        int parts = (int) Math.ceil((double) content.length() / maxLength);
        return Math.max(1, parts);
    }
    
    /**
     * Helper method to check if the message contains non-GSM characters.
     * GSM characters are the standard set supported by most mobile networks.
     * Messages with non-GSM characters require Unicode encoding.
     *
     * @param message The message to check
     * @return true if the message contains non-GSM characters, false otherwise
     */
    private boolean containsNonGsmCharacters(String message) {
        // GSM 03.38 character set (simplified check)
        String gsmChars = "@£$¥èéùìòÇØøÅåΔ_ΦΓΛΩΠΨΣΘΞ^{}\\[~]|€ÆæßÉ!\"#¤%&'()*+,-./0123456789:;<=>?" +
                         "¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà\r\n ";
        
        // Check each character in the message
        for (char c : message.toCharArray()) {
            if (gsmChars.indexOf(c) == -1) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * @return the sender phone number or short code
     */
    public String getFromNumber() {
        return fromNumber;
    }

    /**
     * @param fromNumber the sender phone number or short code to set
     */
    public void setFromNumber(String fromNumber) {
        this.fromNumber = fromNumber;
    }

    /**
     * @return the country code for international SMS
     */
    public String getCountryCode() {
        return countryCode;
    }

    /**
     * @param countryCode the country code for international SMS to set
     */
    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }

    /**
     * @return the type of SMS message (promotional, transactional, etc.)
     */
    public String getMessageType() {
        return messageType;
    }

    /**
     * @param messageType the type of SMS message (promotional, transactional, etc.) to set
     */
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    /**
     * @return the flag indicating if delivery receipt is requested
     */
    public boolean isDeliveryReceiptRequested() {
        return deliveryReceiptRequested;
    }

    /**
     * @param deliveryReceiptRequested the flag to request delivery receipt to set
     */
    public void setDeliveryReceiptRequested(boolean deliveryReceiptRequested) {
        this.deliveryReceiptRequested = deliveryReceiptRequested;
    }

    /**
     * @return the message validity period in minutes
     */
    public Integer getValidityPeriod() {
        return validityPeriod;
    }

    /**
     * @param validityPeriod the message validity period in minutes to set
     */
    public void setValidityPeriod(Integer validityPeriod) {
        this.validityPeriod = validityPeriod;
    }

    @Override
    public boolean validate() {
        // Call parent validation first
        if (!super.validate()) {
            return false;
        }
        
        // Additional SMS-specific validations
        
        // fromNumber should be provided
        if (fromNumber == null || fromNumber.trim().isEmpty()) {
            return false;
        }
        
        // If country code is provided, it should be valid
        if (countryCode != null && !countryCode.trim().isEmpty()) {
            String cc = countryCode.trim();
            if (!cc.matches("^\\+?[0-9]{1,4}$")) {
                return false;
            }
        }
        
        // If validityPeriod is provided, it should be positive
        if (validityPeriod != null && validityPeriod <= 0) {
            return false;
        }
        
        // Ensure channel is set to SMS
        if (getChannel() != NotificationChannel.SMS) {
            return false;
        }
        
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        
        SmsNotificationRequest that = (SmsNotificationRequest) o;
        
        return deliveryReceiptRequested == that.deliveryReceiptRequested &&
               Objects.equals(fromNumber, that.fromNumber) &&
               Objects.equals(countryCode, that.countryCode) &&
               Objects.equals(messageType, that.messageType) &&
               Objects.equals(validityPeriod, that.validityPeriod);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            super.hashCode(),
            fromNumber,
            countryCode,
            messageType,
            deliveryReceiptRequested,
            validityPeriod
        );
    }

    @Override
    public String toString() {
        return "SmsNotificationRequest{" +
               "fromNumber='" + fromNumber + '\'' +
               ", countryCode='" + countryCode + '\'' +
               ", messageType='" + messageType + '\'' +
               ", deliveryReceiptRequested=" + deliveryReceiptRequested +
               ", validityPeriod=" + validityPeriod +
               ", " + super.toString() +
               '}';
    }
    
    // TODO: Add builder pattern specific for SMS notification requests
    
    // FIXME: Improve the non-GSM character detection algorithm for better accuracy
}