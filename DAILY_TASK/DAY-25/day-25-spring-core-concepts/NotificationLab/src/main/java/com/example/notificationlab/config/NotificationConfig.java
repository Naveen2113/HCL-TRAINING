package com.example.notificationlab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Java-based configuration class demonstrating @Configuration and @Bean.
 * Use @Bean when you want explicit control over object creation or when registering
 * classes that are not annotated with @Component (such as third-party classes).
 */
@Configuration
public class NotificationConfig {

    @Bean("customNotificationTemplate")
    public CustomNotificationTemplate customNotificationTemplate() {
        return new CustomNotificationTemplate("[CUSTOM-TEMPLATE]");
    }
}
