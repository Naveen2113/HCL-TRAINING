package com.lms.backend.mapper;

import com.lms.backend.dto.course.CourseResponse;
import com.lms.backend.dto.course.CreateCourseRequest;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    public Course toEntity(CreateCourseRequest request, AppUser instructor) {
        return new Course(
                request.title().trim(),
                request.description(),
                request.category().trim(),
                instructor,
                false
        );
    }

    public CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getDescription(),
                course.getCategory(),
                course.getInstructor().getId(),
                course.getInstructor().getName(),
                course.isPublished(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}
