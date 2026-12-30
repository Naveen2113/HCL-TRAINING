package com.example.assignment10.dependencyinversion;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * High-level service that sends notifications through an injected {@link NotificationSender}.
 *
 * <p>Uses constructor injection instead of instantiating a concrete sender with {@code new}.
 * Because multiple {@link NotificationSender} beans exist, {@link Qualifier} selects the
 * default Spring bean ({@code emailNotificationSender}), while tests can inject any mock
 * or alternative implementation directly through the constructor.
 */
@Service
public class NotificationService {

    private final NotificationSender notificationSender;

    public NotificationService(
            @Qualifier("emailNotificationSender") NotificationSender notificationSender) {
        if (notificationSender == null) {
            throw new IllegalArgumentException("NotificationSender must not be null");
        }
        this.notificationSender = notificationSender;
    }

    public String notifyUser(String recipient, String message) {
        if (recipient == null || recipient.isBlank()) {
            throw new IllegalArgumentException("Recipient must not be blank");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be blank");
        }
        return notificationSender.send(recipient.trim(), message.trim());
    }

    public String getActiveChannel() {
        return notificationSender.getChannel();
    }
}
