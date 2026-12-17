package com.lms.backend.dto.enrolment;

import com.lms.backend.entity.enums.EnrolmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request payload to update enrolment status")
public record UpdateEnrolmentStatusRequest(
        @NotNull(message = "Enrolment status is required")
        EnrolmentStatus status
) {
}
