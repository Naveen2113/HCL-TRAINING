package com.lms.backend.dto.assignment;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Assignment response DTO")
public record AssignmentResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String title,
        String description,
        LocalDateTime deadline,
        Integer maximumMarks,
        LocalDateTime createdAt
) {
}
