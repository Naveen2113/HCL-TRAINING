package com.example.assignment10.factory;

/**
 * Concrete Email notification created by {@link NotificationFactory}.
 */
public class EmailNotification implements Notification {

    @Override
    public String send(String recipient, String message) {
        return "Email sent to " + recipient + ": " + message;
    }

    @Override
    public String getType() {
        return "EMAIL";
    }
}
