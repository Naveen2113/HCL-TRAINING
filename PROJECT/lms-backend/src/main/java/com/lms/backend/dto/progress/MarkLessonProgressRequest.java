package com.lms.backend.dto.progress;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request payload to mark a lesson as completed or incomplete")
public record MarkLessonProgressRequest(
        @NotNull(message = "Learner ID is required")
        @Positive(message = "Learner ID must be a positive number")
        Long learnerId,

        @NotNull(message = "Lesson ID is required")
        @Positive(message = "Lesson ID must be a positive number")
        Long lessonId,

        @NotNull(message = "Completed status is required")
        Boolean completed
) {
}
