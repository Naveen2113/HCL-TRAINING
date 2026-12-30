package com.example.assignment10.factory;

/**
 * Concrete SMS notification created by {@link NotificationFactory}.
 */
public class SmsNotification implements Notification {

    @Override
    public String send(String recipient, String message) {
        return "SMS sent to " + recipient + ": " + message;
    }

    @Override
    public String getType() {
        return "SMS";
    }
}
