package com.hcl.courseservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("prod")
class ProdProfilePropertiesTest {

    @Autowired
    private CourseProperties courseProperties;

    @Test
    void loadsProdProfileConfiguration() {
        assertThat(courseProperties.getAppName()).isEqualTo("Course Service (PROD)");
        assertThat(courseProperties.getDefaultDuration()).isEqualTo(45);
        assertThat(courseProperties.getMaxCourses()).isEqualTo(500);
    }
}
