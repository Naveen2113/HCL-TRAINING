package com.lms.backend.dto.lesson;

import com.lms.backend.entity.enums.LessonType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to create a lesson")
public record CreateLessonRequest(
        @NotNull(message = "Module ID is required")
        @Positive(message = "Module ID must be a positive number")
        Long moduleId,

        @NotBlank(message = "Lesson title cannot be empty")
        @Size(max = 200, message = "Lesson title cannot exceed 200 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotBlank(message = "Lesson content cannot be empty")
        @Size(max = 50000, message = "Lesson content cannot exceed 50000 characters")
        String content,

        @NotNull(message = "Lesson type is required")
        LessonType lessonType,

        @NotNull(message = "Lesson order is required")
        @Min(value = 1, message = "Lesson order must be at least 1")
        @Max(value = 1000, message = "Lesson order cannot exceed 1000")
        Integer lessonOrder,

        @NotNull(message = "Duration is required")
        @Positive(message = "Lesson duration must be positive (in minutes)")
        @Max(value = 1440, message = "Lesson duration cannot exceed 1440 minutes")
        Integer duration
) {
}
