package com.example.notificationlab.service;

import com.example.notificationlab.notification.NotificationSender;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Service layer bean demonstrating Constructor Injection and @Qualifier overriding @Primary.
 */
@Service
public class NotificationService {

    private final NotificationSender notificationSender;

    public NotificationService(@Qualifier("emailNotificationSender") NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    public void sendNotification(String message) {
        System.out.println("[NotificationService] Using injected sender: "
                + notificationSender.getClass().getSimpleName());
        notificationSender.sendNotification(message);
    }

    public String getInjectedSenderName() {
        return notificationSender.getClass().getSimpleName();
    }
}
