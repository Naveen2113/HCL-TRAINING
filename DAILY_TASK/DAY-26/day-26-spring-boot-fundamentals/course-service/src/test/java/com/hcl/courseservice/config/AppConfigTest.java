package com.hcl.courseservice.config;

import com.hcl.courseservice.config.AppConfig.CourseNotice;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

class AppConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(AppConfig.class))
            .withUserConfiguration(TestConfig.class)
            .withPropertyValues("app.course.app-name=Course Service");

    @Test
    void registersDefaultCourseNoticeWhenNoneExists() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(CourseNotice.class);
            assertThat(context.getBean(CourseNotice.class).getMessage())
                    .isEqualTo("Welcome to Course Service");
        });
    }

    @Test
    void backsOffWhenCustomCourseNoticeBeanIsPresent() {
        contextRunner
                .withUserConfiguration(CustomNoticeConfig.class)
                .run(context -> {
                    assertThat(context).hasSingleBean(CourseNotice.class);
                    assertThat(context.getBean(CourseNotice.class).getMessage())
                            .isEqualTo("Custom Notice");
                });
    }

    @Test
    void backsOffWhenCoursePropertiesClassIsMissing() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(AppConfig.class))
                .withClassLoader(new FilteredClassLoader(CourseProperties.class))
                .run(context -> assertThat(context).doesNotHaveBean(CourseNotice.class));
    }

    @Configuration
    @EnableConfigurationProperties(CourseProperties.class)
    static class TestConfig {
    }

    @Configuration
    static class CustomNoticeConfig {
        @Bean
        CourseNotice customCourseNotice() {
            return new CourseNotice("Custom Notice");
        }
    }
}
