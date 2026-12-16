package com.hcl.courseservice.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(CourseProperties.class)
public class AppConfig {

    // Registered only if no custom CourseNotice bean is already defined in the context
    @Bean
    @ConditionalOnMissingBean(CourseNotice.class)
    public CourseNotice defaultCourseNotice(CourseProperties courseProperties) {
        return new CourseNotice("Welcome to " + courseProperties.getAppName());
    }

    public static class CourseNotice {

        private final String message;

        public CourseNotice(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}
