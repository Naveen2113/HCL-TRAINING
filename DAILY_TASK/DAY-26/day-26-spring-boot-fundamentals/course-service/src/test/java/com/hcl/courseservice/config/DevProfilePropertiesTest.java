package com.hcl.courseservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("dev")
class DevProfilePropertiesTest {

    @Autowired
    private CourseProperties courseProperties;

    @Test
    void loadsDevProfileConfiguration() {
        assertThat(courseProperties.getAppName()).isEqualTo("Course Service (DEV)");
        assertThat(courseProperties.getDefaultDuration()).isEqualTo(15);
        assertThat(courseProperties.getMaxCourses()).isEqualTo(25);
    }
}
