package com.lms.backend.dto.progress;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Lesson progress response DTO")
public record ProgressResponse(
        Long id,
        Long learnerId,
        String learnerName,
        Long courseId,
        String courseTitle,
        Long lessonId,
        String lessonTitle,
        boolean completed,
        LocalDateTime completedAt
) {
}
