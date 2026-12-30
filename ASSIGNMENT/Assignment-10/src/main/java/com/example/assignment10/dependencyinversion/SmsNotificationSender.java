package com.example.assignment10.dependencyinversion;

import org.springframework.stereotype.Component;

/**
 * SMS implementation of {@link NotificationSender}.
 */
@Component("smsNotificationSender")
public class SmsNotificationSender implements NotificationSender {

    @Override
    public String send(String recipient, String message) {
        return "SMS sent to " + recipient + ": " + message;
    }

    @Override
    public String getChannel() {
        return "SMS";
    }
}
