package com.lms.backend.dto.lesson;

import com.lms.backend.entity.enums.LessonType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to partially update selected lesson fields (PATCH)")
public record PatchLessonRequest(
        @Pattern(regexp = ".*\\S.*", message = "Lesson title cannot be blank")
        @Size(min = 1, max = 200, message = "Lesson title must be between 1 and 200 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @Pattern(regexp = ".*\\S.*", message = "Lesson content cannot be blank")
        @Size(max = 50000, message = "Lesson content cannot exceed 50000 characters")
        String content,

        LessonType lessonType,

        @Min(value = 1, message = "Lesson order must be at least 1")
        @Max(value = 1000, message = "Lesson order cannot exceed 1000")
        Integer lessonOrder,

        @Positive(message = "Lesson duration must be positive (in minutes)")
        @Max(value = 1440, message = "Lesson duration cannot exceed 1440 minutes")
        Integer duration
) {
}
