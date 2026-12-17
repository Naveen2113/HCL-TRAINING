package com.lms.backend.dto.lesson;

import com.lms.backend.entity.enums.LessonType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Lesson response DTO")
public record LessonResponse(
        Long id,
        Long moduleId,
        String moduleTitle,
        String title,
        String description,
        String content,
        LessonType lessonType,
        Integer lessonOrder,
        Integer duration
) {
}
