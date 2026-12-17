package com.lms.backend.dto.assignment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Schema(description = "Request payload to fully update an assignment (PUT)")
public record UpdateAssignmentRequest(
        @NotBlank(message = "Assignment title cannot be empty")
        @Size(max = 200, message = "Assignment title cannot exceed 200 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotNull(message = "Deadline is required")
        LocalDateTime deadline,

        @NotNull(message = "Maximum marks is required")
        @Positive(message = "Maximum marks must be positive")
        @Max(value = 1000, message = "Maximum marks cannot exceed 1000")
        Integer maximumMarks
) {
}
