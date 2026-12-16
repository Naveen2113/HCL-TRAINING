package com.hcl.courseservice.repository;

import com.hcl.courseservice.model.Course;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
public class CourseRepository {

    private final List<Course> courses = new ArrayList<>();

    public CourseRepository() {
        courses.add(new Course(1L, "Java Fundamentals", "Core Java syntax, OOP, collections, and exceptions", 20));
        courses.add(new Course(2L, "Spring Core", "IoC container, dependency injection, and bean lifecycle", 15));
        courses.add(new Course(3L, "Spring Boot Fundamentals", "Auto-configuration, starters, profiles, and actuator", 30));
        courses.add(new Course(4L, "REST APIs with Spring Web", "Building JSON web endpoints using Spring MVC", 25));
    }

    public List<Course> findAll() {
        return Collections.unmodifiableList(courses);
    }

    public Optional<Course> findById(Long id) {
        return courses.stream()
                .filter(course -> course.getId().equals(id))
                .findFirst();
    }
}
