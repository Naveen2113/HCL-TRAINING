package com.example.assignment10;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for Assignment 10 — SOLID Principles and Design Patterns.
 */
@SpringBootApplication
public class Assignment10Application {

    private static final Logger logger = LoggerFactory.getLogger(Assignment10Application.class);

    public static void main(String[] args) {
        logger.info("Starting Assignment 10 - SOLID Principles and Design Patterns application");
        SpringApplication.run(Assignment10Application.class, args);
    }
}
