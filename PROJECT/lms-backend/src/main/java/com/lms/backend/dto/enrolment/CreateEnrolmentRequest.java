package com.lms.backend.dto.enrolment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Request payload to enrol a learner in a course")
public record CreateEnrolmentRequest(
        @NotNull(message = "Learner ID is required")
        @Positive(message = "Learner ID must be a positive number")
        Long learnerId,

        @NotNull(message = "Course ID is required")
        @Positive(message = "Course ID must be a positive number")
        Long courseId
) {
}
