package com.lms.backend.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to create a new course")
public record CreateCourseRequest(
        @NotBlank(message = "Course title cannot be empty")
        @Size(max = 200, message = "Course title cannot exceed 200 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @NotBlank(message = "Course category cannot be empty")
        @Size(max = 100, message = "Category cannot exceed 100 characters")
        String category,

        @NotNull(message = "Instructor ID is required")
        @Positive(message = "Instructor ID must be a positive number")
        Long instructorId
) {
}
