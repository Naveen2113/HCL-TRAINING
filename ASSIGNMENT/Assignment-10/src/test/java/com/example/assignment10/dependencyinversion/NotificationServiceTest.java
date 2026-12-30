package com.example.assignment10.dependencyinversion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationSender notificationSender;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(notificationSender);
    }

    @Test
    void notifyUser_delegatesToInjectedSender() {
        when(notificationSender.send("arun@example.com", "Welcome")).thenReturn("OK");

        String result = notificationService.notifyUser("  arun@example.com  ", "  Welcome  ");

        assertEquals("OK", result);
        verify(notificationSender).send("arun@example.com", "Welcome");
    }

    @Test
    void getActiveChannel_delegatesToInjectedSender() {
        when(notificationSender.getChannel()).thenReturn("EMAIL");

        assertEquals("EMAIL", notificationService.getActiveChannel());
        verify(notificationSender).getChannel();
    }

    @Test
    void notifyUser_blankRecipientOrMessage_throwsWithoutCallingSender() {
        assertThrows(IllegalArgumentException.class, () -> notificationService.notifyUser(" ", "Hello"));
        assertThrows(IllegalArgumentException.class, () -> notificationService.notifyUser("a@b.com", ""));
        verifyNoInteractions(notificationSender);
    }

    @Test
    void constructor_nullSender_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new NotificationService(null));
    }

    @Test
    void concreteSenders_canBeInjectedInterchangeably() {
        NotificationService emailService = new NotificationService(new EmailNotificationSender());
        NotificationService smsService = new NotificationService(new SmsNotificationSender());

        assertTrue(emailService.notifyUser("a@example.com", "Hi").startsWith("EMAIL"));
        assertTrue(smsService.notifyUser("+919876543210", "Hi").startsWith("SMS"));
        assertEquals("EMAIL", emailService.getActiveChannel());
        assertEquals("SMS", smsService.getActiveChannel());
    }
}
