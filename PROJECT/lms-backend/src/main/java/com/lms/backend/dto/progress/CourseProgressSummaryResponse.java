package com.lms.backend.dto.progress;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Course progress summary response DTO")
public record CourseProgressSummaryResponse(
        Long learnerId,
        String learnerName,
        Long courseId,
        String courseTitle,
        long completedLessons,
        long totalLessons,
        double progressPercentage
) {
}
