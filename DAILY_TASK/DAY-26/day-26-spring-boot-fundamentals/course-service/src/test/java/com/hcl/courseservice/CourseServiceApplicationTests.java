package com.hcl.courseservice;

import com.hcl.courseservice.config.AppConfig.CourseNotice;
import com.hcl.courseservice.config.CourseProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class CourseServiceApplicationTests {

    @Autowired
    private CourseProperties courseProperties;

    @Autowired
    private CourseNotice courseNotice;

    @Test
    void contextLoadsAndBindsDefaultProperties() {
        assertThat(courseProperties.getAppName()).isEqualTo("Course Service");
        assertThat(courseProperties.getDefaultDuration()).isEqualTo(30);
        assertThat(courseProperties.getMaxCourses()).isEqualTo(100);
        assertThat(courseNotice.getMessage()).isEqualTo("Welcome to Course Service");
    }
}
