package com.lms.backend.dto.grade;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Grade response DTO")
public record GradeResponse(
        Long id,
        Long submissionId,
        Long assignmentId,
        String assignmentTitle,
        Long learnerId,
        String learnerName,
        Long instructorId,
        String instructorName,
        Integer marksObtained,
        Integer maximumMarks,
        String feedback,
        LocalDateTime gradedAt
) {
}
