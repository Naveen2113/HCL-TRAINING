package com.example.assignment10.factory;

import org.springframework.stereotype.Component;

/**
 * Simple Factory that centralizes creation of {@link Notification} implementations.
 *
 * <p>Clients request a notification by type (e.g., {@code "EMAIL"} or {@code "SMS"})
 * without needing to know or directly instantiate the concrete classes.
 */
@Component
public class NotificationFactory {

    public Notification createNotification(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Notification type must not be null or blank");
        }
        return switch (type.trim().toUpperCase()) {
            case "EMAIL" -> new EmailNotification();
            case "SMS" -> new SmsNotification();
            default -> throw new IllegalArgumentException("Unsupported notification type: " + type);
        };
    }
}
