package com.example.assignment9.config;

import org.springframework.boot.actuate.info.Info;
import org.springframework.boot.actuate.info.InfoContributor;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Contributes strictly non-sensitive application metadata to {@code /actuator/info}
 * while keeping {@code management.info.env.enabled=false}.
 */
@Component
public class AppInfoContributor implements InfoContributor {

    @Override
    public void contribute(Info.Builder builder) {
        builder.withDetail("app", Map.of(
                "name", "Assignment 9 - Student Management API",
                "description", "Spring Boot SLF4J Logging, Correlation IDs, and Monitoring Demo",
                "version", "1.0.0"
        ));
    }
}
