package com.example.assignment10.factory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationFactoryTest {

    private NotificationFactory factory;

    @BeforeEach
    void setUp() {
        factory = new NotificationFactory();
    }

    @Test
    void createNotification_email_returnsEmailNotification() {
        Notification notification = factory.createNotification("email");

        assertInstanceOf(EmailNotification.class, notification);
        assertEquals("EMAIL", notification.getType());
        assertTrue(notification.send("arun@example.com", "Hello").contains("Email sent"));
    }

    @Test
    void createNotification_sms_returnsSmsNotification() {
        Notification notification = factory.createNotification("  SMS  ");

        assertInstanceOf(SmsNotification.class, notification);
        assertEquals("SMS", notification.getType());
        assertTrue(notification.send("+919876543210", "OTP 1234").contains("SMS sent"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "PUSH", "FAX"})
    void createNotification_invalidOrUnsupportedType_throwsException(String type) {
        assertThrows(IllegalArgumentException.class, () -> factory.createNotification(type));
    }
}
