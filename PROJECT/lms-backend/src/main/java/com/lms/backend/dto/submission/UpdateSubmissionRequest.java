package com.lms.backend.dto.submission;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to update a submission before deadline")
public record UpdateSubmissionRequest(
        @NotBlank(message = "Submission text cannot be empty")
        @Size(max = 10000, message = "Submission text cannot exceed 10000 characters")
        String submissionText
) {
}
