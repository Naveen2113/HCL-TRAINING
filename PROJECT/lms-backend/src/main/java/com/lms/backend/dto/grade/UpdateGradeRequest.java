package com.lms.backend.dto.grade;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to update a grade")
public record UpdateGradeRequest(
        @NotNull(message = "Marks obtained is required")
        @PositiveOrZero(message = "Marks obtained cannot be negative")
        Integer marksObtained,

        @Size(max = 2000, message = "Feedback cannot exceed 2000 characters")
        String feedback
) {
}
