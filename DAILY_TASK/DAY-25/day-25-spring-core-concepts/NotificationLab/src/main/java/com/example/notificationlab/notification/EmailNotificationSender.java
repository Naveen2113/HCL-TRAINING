package com.example.notificationlab.notification;

import org.springframework.stereotype.Component;

/**
 * Email implementation of NotificationSender registered with a custom bean name.
 */
@Component("emailNotificationSender")
public class EmailNotificationSender implements NotificationSender {

    @Override
    public void sendNotification(String message) {
        System.out.println("[EMAIL] Sending Email Notification -> " + message);
    }
}
