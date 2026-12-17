package com.lms.backend.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Course response DTO")
public record CourseResponse(
        Long id,
        String title,
        String description,
        String category,
        Long instructorId,
        String instructorName,
        boolean published,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
