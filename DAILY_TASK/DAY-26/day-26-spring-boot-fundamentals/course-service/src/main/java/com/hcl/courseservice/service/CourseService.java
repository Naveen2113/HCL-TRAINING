package com.hcl.courseservice.service;

import com.hcl.courseservice.config.AppConfig.CourseNotice;
import com.hcl.courseservice.config.CourseProperties;
import com.hcl.courseservice.model.Course;
import com.hcl.courseservice.repository.CourseRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseProperties courseProperties;
    private final CourseNotice courseNotice;

    public CourseService(CourseRepository courseRepository,
                         CourseProperties courseProperties,
                         CourseNotice courseNotice) {
        this.courseRepository = courseRepository;
        this.courseProperties = courseProperties;
        this.courseNotice = courseNotice;
    }

    public List<Course> getAllCourses() {
        List<Course> allCourses = courseRepository.findAll();
        int maxAllowed = courseProperties.getMaxCourses();
        if (maxAllowed <= 0) {
            return List.of();
        }
        if (allCourses.size() <= maxAllowed) {
            return allCourses;
        }
        return allCourses.subList(0, maxAllowed);
    }

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public Map<String, Object> getCourseSettings() {
        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put("appName", courseProperties.getAppName());
        settings.put("defaultDuration", courseProperties.getDefaultDuration());
        settings.put("maxCourses", courseProperties.getMaxCourses());
        settings.put("notice", courseNotice.getMessage());
        return settings;
    }
}
