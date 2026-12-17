package com.lms.backend.dto.submission;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to submit an assignment")
public record CreateSubmissionRequest(
        @NotNull(message = "Assignment ID is required")
        @Positive(message = "Assignment ID must be a positive number")
        Long assignmentId,

        @NotNull(message = "Learner ID is required")
        @Positive(message = "Learner ID must be a positive number")
        Long learnerId,

        @NotBlank(message = "Submission text cannot be empty")
        @Size(max = 10000, message = "Submission text cannot exceed 10000 characters")
        String submissionText
) {
}
