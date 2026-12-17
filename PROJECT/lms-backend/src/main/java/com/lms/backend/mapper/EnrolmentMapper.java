package com.lms.backend.mapper;

import com.lms.backend.dto.enrolment.EnrolmentResponse;
import com.lms.backend.entity.Enrolment;
import org.springframework.stereotype.Component;

@Component
public class EnrolmentMapper {

    public EnrolmentResponse toResponse(Enrolment enrolment) {
        return new EnrolmentResponse(
                enrolment.getId(),
                enrolment.getLearner().getId(),
                enrolment.getLearner().getName(),
                enrolment.getLearner().getEmail(),
                enrolment.getCourse().getId(),
                enrolment.getCourse().getTitle(),
                enrolment.getStatus(),
                enrolment.getEnrolledAt()
        );
    }
}
