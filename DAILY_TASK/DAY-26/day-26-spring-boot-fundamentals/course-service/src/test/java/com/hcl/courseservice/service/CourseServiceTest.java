package com.hcl.courseservice.service;

import com.hcl.courseservice.config.AppConfig.CourseNotice;
import com.hcl.courseservice.config.CourseProperties;
import com.hcl.courseservice.model.Course;
import com.hcl.courseservice.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class CourseServiceTest {

    private CourseService courseService;

    @BeforeEach
    void setUp() {
        CourseRepository repository = new CourseRepository();
        CourseProperties properties = new CourseProperties();
        properties.setAppName("Test Course Service");
        properties.setDefaultDuration(20);
        properties.setMaxCourses(2);

        CourseNotice notice = new CourseNotice("Welcome to Test Course Service");
        courseService = new CourseService(repository, properties, notice);
    }

    @Test
    void getAllCoursesRespectsMaxCoursesProperty() {
        List<Course> courses = courseService.getAllCourses();
        assertThat(courses).hasSize(2);
        assertThat(courses.get(0).getName()).isEqualTo("Java Fundamentals");
    }

    @Test
    void getCourseByIdReturnsMatchingCourse() {
        Optional<Course> course = courseService.getCourseById(3L);
        assertThat(course).isPresent();
        assertThat(course.get().getName()).isEqualTo("Spring Boot Fundamentals");
    }

    @Test
    void getCourseByIdReturnsEmptyWhenNotFound() {
        Optional<Course> course = courseService.getCourseById(999L);
        assertThat(course).isEmpty();
    }

    @Test
    void getCourseSettingsReturnsExternalizedValues() {
        Map<String, Object> settings = courseService.getCourseSettings();
        assertThat(settings)
                .containsEntry("appName", "Test Course Service")
                .containsEntry("defaultDuration", 20)
                .containsEntry("maxCourses", 2)
                .containsEntry("notice", "Welcome to Test Course Service");
    }
}
