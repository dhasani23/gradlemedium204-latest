package com.gradlemedium204.notification.enums;

/**
 * Enumeration defining the possible states of a notification throughout its lifecycle.
 * This enum tracks a notification from its creation through processing until it reaches
 * a terminal state (delivered, failed, or cancelled).
 */
public enum NotificationStatus {

    /**
     * Notification is queued and awaiting processing
     */
    PENDING {
        @Override
        public boolean isTerminalState() {
            return false;
        }

        @Override
        public boolean canRetry() {
            return false; // Not failed yet, no retry needed
        }
    },

    /**
     * Notification is currently being processed for delivery
     */
    PROCESSING {
        @Override
        public boolean isTerminalState() {
            return false;
        }

        @Override
        public boolean canRetry() {
            return false; // Still in progress, no retry needed
        }
    },

    /**
     * Notification has been successfully sent to the delivery service
     */
    SENT {
        @Override
        public boolean isTerminalState() {
            return false;
        }

        @Override
        public boolean canRetry() {
            return false; // Successfully sent to delivery service, no retry needed
        }
    },

    /**
     * Notification has been successfully delivered to the recipient
     */
    DELIVERED {
        @Override
        public boolean isTerminalState() {
            return true;
        }

        @Override
        public boolean canRetry() {
            return false; // Successfully delivered, no retry needed
        }
    },

    /**
     * Notification delivery failed and requires retry or manual intervention
     */
    FAILED {
        @Override
        public boolean isTerminalState() {
            return true;
        }

        @Override
        public boolean canRetry() {
            return true; // Failed notifications can be retried
        }
    },

    /**
     * Notification was cancelled before delivery
     */
    CANCELLED {
        @Override
        public boolean isTerminalState() {
            return true;
        }

        @Override
        public boolean canRetry() {
            return false; // Cancelled notifications should not be retried
        }
    };

    /**
     * Check if the notification status represents a final state.
     * Terminal states are those where no further processing is expected
     * unless explicitly requested (like in the case of retrying a failed notification).
     *
     * @return true if this is a terminal state, false otherwise
     */
    public abstract boolean isTerminalState();

    /**
     * Check if the notification can be retried based on current status.
     * Only failed notifications can typically be retried.
     *
     * @return true if the notification can be retried, false otherwise
     */
    public abstract boolean canRetry();
    
    /**
     * Checks if the notification is in an active state where it's being processed.
     * 
     * @return true if the notification is in an active processing state
     */
    public boolean isActive() {
        return this == PROCESSING;
    }
    
    /**
     * Checks if the notification has been sent but delivery confirmation is pending.
     * 
     * @return true if the notification has been sent but not confirmed delivered
     */
    public boolean isPendingDeliveryConfirmation() {
        return this == SENT;
    }
    
    // TODO: Add metrics tracking for status transitions
    
    // FIXME: Consider adding a PARTIALLY_DELIVERED status for batch notifications
}