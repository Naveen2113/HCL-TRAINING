package com.lms.backend.dto.enrolment;

import com.lms.backend.entity.enums.EnrolmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Enrolment response DTO")
public record EnrolmentResponse(
        Long id,
        Long learnerId,
        String learnerName,
        String learnerEmail,
        Long courseId,
        String courseTitle,
        EnrolmentStatus status,
        LocalDateTime enrolledAt
) {
}
