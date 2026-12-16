package com.example.notificationlab.notification;

/**
 * Contract for sending notifications across different channels.
 */
public interface NotificationSender {

    void sendNotification(String message);
}
