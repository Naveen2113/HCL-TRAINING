package com.example.assignment10.factory;

/**
 * Common interface for notifications created by {@link NotificationFactory}.
 */
public interface Notification {

    String send(String recipient, String message);

    String getType();
}
