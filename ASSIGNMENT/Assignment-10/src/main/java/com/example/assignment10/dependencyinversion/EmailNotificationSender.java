package com.example.assignment10.dependencyinversion;

import org.springframework.stereotype.Component;

/**
 * Email implementation of {@link NotificationSender}.
 */
@Component("emailNotificationSender")
public class EmailNotificationSender implements NotificationSender {

    @Override
    public String send(String recipient, String message) {
        return "EMAIL sent to " + recipient + ": " + message;
    }

    @Override
    public String getChannel() {
        return "EMAIL";
    }
}
