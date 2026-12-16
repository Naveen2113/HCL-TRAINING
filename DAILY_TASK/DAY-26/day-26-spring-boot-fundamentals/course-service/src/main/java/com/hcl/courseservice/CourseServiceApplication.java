package com.hcl.courseservice;

import com.hcl.courseservice.config.AppConfig.CourseNotice;
import com.hcl.courseservice.config.CourseProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableConfigurationProperties(CourseProperties.class)
public class CourseServiceApplication {

    private static final Logger logger = LoggerFactory.getLogger(CourseServiceApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner startupSummary(CourseProperties courseProperties, CourseNotice courseNotice) {
        return args -> {
            logger.info("Course Service started -> appName='{}', defaultDuration={} mins, maxCourses={}",
                    courseProperties.getAppName(),
                    courseProperties.getDefaultDuration(),
                    courseProperties.getMaxCourses());
            logger.info("Active CourseNotice bean -> {}", courseNotice.getMessage());
        };
    }
}
