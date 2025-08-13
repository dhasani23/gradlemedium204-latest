package com.gradlemedium204.notification.enums;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Enumeration defining different template types for notification content formatting.
 * Each template type supports specific notification channels and may require
 * specialized processing before sending.
 */
public enum TemplateType {
    
    /**
     * Plain text template without formatting.
     * Supported by all notification channels, requires minimal processing.
     */
    PLAIN_TEXT {
        @Override
        public Set<NotificationChannel> getSupportedChannels() {
            // Plain text is supported by all channels
            return EnumSet.allOf(NotificationChannel.class);
        }
        
        @Override
        public boolean requiresProcessing() {
            // Plain text templates require minimal processing
            return false;
        }
    },
    
    /**
     * HTML formatted template for rich content.
     * Primarily supported by email, requires rendering and sanitization.
     */
    HTML {
        @Override
        public Set<NotificationChannel> getSupportedChannels() {
            return EnumSet.of(NotificationChannel.EMAIL, NotificationChannel.IN_APP);
        }
        
        @Override
        public boolean requiresProcessing() {
            // HTML requires rendering and sanitization
            return true;
        }
    },
    
    /**
     * Markdown formatted template.
     * Needs to be converted to appropriate format based on the target channel.
     */
    MARKDOWN {
        @Override
        public Set<NotificationChannel> getSupportedChannels() {
            return EnumSet.of(
                NotificationChannel.EMAIL,
                NotificationChannel.IN_APP,
                NotificationChannel.PUSH
            );
        }
        
        @Override
        public boolean requiresProcessing() {
            // Markdown needs to be converted to HTML or plain text
            return true;
        }
    },
    
    /**
     * JSON structured template for push notifications.
     * Used primarily for mobile push notifications with structured data.
     */
    JSON {
        @Override
        public Set<NotificationChannel> getSupportedChannels() {
            return EnumSet.of(NotificationChannel.PUSH, NotificationChannel.IN_APP);
        }
        
        @Override
        public boolean requiresProcessing() {
            // JSON templates require validation and structure processing
            return true;
        }
    };
    
    // Cache for channel compatibility lookups
    private static final Map<NotificationChannel, Set<TemplateType>> CHANNEL_COMPATIBILITY_MAP = new HashMap<>();
    
    static {
        // Initialize the channel compatibility map for faster lookups
        for (NotificationChannel channel : NotificationChannel.values()) {
            EnumSet<TemplateType> compatibleTypes = EnumSet.noneOf(TemplateType.class);
            
            for (TemplateType type : TemplateType.values()) {
                if (type.getSupportedChannels().contains(channel)) {
                    compatibleTypes.add(type);
                }
            }
            
            CHANNEL_COMPATIBILITY_MAP.put(channel, Collections.unmodifiableSet(compatibleTypes));
        }
    }
    
    /**
     * Get the notification channels that support this template type.
     * 
     * @return Set of notification channels supporting this template type
     */
    public abstract Set<NotificationChannel> getSupportedChannels();
    
    /**
     * Check if the template type requires special processing before sending.
     * Processing may include rendering, variable substitution, or format conversion.
     * 
     * @return true if processing is required, false otherwise
     */
    public abstract boolean requiresProcessing();
    
    /**
     * Utility method to get all template types compatible with a specific channel.
     * 
     * @param channel the notification channel to check
     * @return set of compatible template types
     */
    public static Set<TemplateType> getCompatibleTypes(NotificationChannel channel) {
        return CHANNEL_COMPATIBILITY_MAP.getOrDefault(channel, Collections.emptySet());
    }
    
    /**
     * Check if this template type is compatible with the given notification channel.
     * 
     * @param channel the notification channel to check
     * @return true if compatible, false otherwise
     */
    public boolean isCompatibleWith(NotificationChannel channel) {
        return getSupportedChannels().contains(channel);
    }
    
    /**
     * Get the default template type for a notification channel.
     * 
     * @param channel the notification channel
     * @return the default template type for the channel
     */
    public static TemplateType getDefaultForChannel(NotificationChannel channel) {
        // Default to PLAIN_TEXT for most channels as it's universally supported
        switch (channel) {
            case EMAIL:
                return HTML;
            case PUSH:
                return JSON;
            default:
                return PLAIN_TEXT;
        }
    }
}