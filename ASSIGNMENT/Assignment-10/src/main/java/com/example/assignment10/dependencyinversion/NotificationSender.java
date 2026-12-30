package com.example.assignment10.dependencyinversion;

/**
 * High-level abstraction for sending notifications.
 *
 * <p>Demonstrates the Dependency Inversion Principle (DIP): both high-level
 * ({@link NotificationService}) and low-level modules ({@link EmailNotificationSender},
 * {@link SmsNotificationSender}) depend on this abstraction rather than on each other.
 */
public interface NotificationSender {

    String send(String recipient, String message);

    String getChannel();
}
