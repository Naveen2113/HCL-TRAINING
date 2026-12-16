package com.example.notificationlab.notification;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * SMS implementation of NotificationSender marked as @Primary so Spring selects it by default
 * when no @Qualifier is specified.
 */
@Component("smsNotificationSender")
@Primary
public class SMSNotificationSender implements NotificationSender {

    @Override
    public void sendNotification(String message) {
        System.out.println("[SMS] Sending SMS Notification -> " + message);
    }
}
