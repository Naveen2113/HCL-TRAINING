package com.lms.backend.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to partially update selected course fields (PATCH)")
public record PatchCourseRequest(
        @Pattern(regexp = ".*\\S.*", message = "Course title cannot be blank")
        @Size(min = 1, max = 200, message = "Course title must be between 1 and 200 characters")
        String title,

        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description,

        @Pattern(regexp = ".*\\S.*", message = "Course category cannot be blank")
        @Size(min = 1, max = 100, message = "Category must be between 1 and 100 characters")
        String category,

        Boolean published
) {
}
