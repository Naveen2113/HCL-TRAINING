package com.lms.backend.dto.module;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Course module response DTO")
public record ModuleResponse(
        Long id,
        Long courseId,
        String courseTitle,
        String title,
        String description,
        Integer moduleOrder
) {
}
