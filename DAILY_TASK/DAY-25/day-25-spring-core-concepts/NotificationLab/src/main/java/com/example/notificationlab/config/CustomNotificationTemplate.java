package com.example.notificationlab.config;

/**
 * Plain Java class (no @Component annotation) registered manually as a Spring Bean
 * using @Bean inside NotificationConfig.
 */
public class CustomNotificationTemplate {

    private final String templatePrefix;

    public CustomNotificationTemplate(String templatePrefix) {
        this.templatePrefix = templatePrefix;
    }

    public String formatMessage(String message) {
        return templatePrefix + " " + message;
    }

    public String getTemplatePrefix() {
        return templatePrefix;
    }
}
