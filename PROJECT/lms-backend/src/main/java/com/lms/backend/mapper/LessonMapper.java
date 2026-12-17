package com.lms.backend.mapper;

import com.lms.backend.dto.lesson.CreateLessonRequest;
import com.lms.backend.dto.lesson.LessonResponse;
import com.lms.backend.entity.CourseModule;
import com.lms.backend.entity.Lesson;
import org.springframework.stereotype.Component;

@Component
public class LessonMapper {

    public Lesson toEntity(CreateLessonRequest request, CourseModule module) {
        return new Lesson(
                request.title().trim(),
                request.description(),
                request.content(),
                request.lessonType(),
                request.lessonOrder(),
                request.duration(),
                module
        );
    }

    public LessonResponse toResponse(Lesson lesson) {
        return new LessonResponse(
                lesson.getId(),
                lesson.getModule().getId(),
                lesson.getModule().getTitle(),
                lesson.getTitle(),
                lesson.getDescription(),
                lesson.getContent(),
                lesson.getLessonType(),
                lesson.getLessonOrder(),
                lesson.getDuration()
        );
    }
}
