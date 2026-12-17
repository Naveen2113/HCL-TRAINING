package com.lms.backend.dto.submission;

import com.lms.backend.entity.enums.SubmissionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Assignment submission response DTO")
public record SubmissionResponse(
        Long id,
        Long assignmentId,
        String assignmentTitle,
        Long learnerId,
        String learnerName,
        String submissionText,
        LocalDateTime submittedAt,
        SubmissionStatus status
) {
}
