package com.example.assignment9;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

/**
 * Entry point for the Assignment 9 Student Management Spring Boot application
 * demonstrating SLF4J logging, Logback, MDC correlation IDs, log sanitization,
 * and Spring Boot Actuator monitoring.
 */
@SpringBootApplication
public class Assignment9Application {

    private static final Logger logger = LoggerFactory.getLogger(Assignment9Application.class);

    private final Environment environment;

    public Assignment9Application(Environment environment) {
        this.environment = environment;
    }

    public static void main(String[] args) {
        logger.info("Starting Assignment 9 Student Management application");
        SpringApplication.run(Assignment9Application.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logApplicationStartup() {
        String appName = environment.getProperty("spring.application.name", "assignment-9");
        String[] activeProfiles = environment.getActiveProfiles();
        String profiles = activeProfiles.length > 0 ? String.join(",", activeProfiles) : "default";
        String port = environment.getProperty("local.server.port",
                environment.getProperty("server.port", "8080"));

        logger.info("Application started successfully: name={}, profiles={}, port={}",
                appName, profiles, port);
    }
}
