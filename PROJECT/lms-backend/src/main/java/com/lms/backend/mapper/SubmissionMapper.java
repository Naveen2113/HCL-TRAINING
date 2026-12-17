package com.lms.backend.mapper;

import com.lms.backend.dto.submission.SubmissionResponse;
import com.lms.backend.entity.Submission;
import org.springframework.stereotype.Component;

@Component
public class SubmissionMapper {

    public SubmissionResponse toResponse(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getAssignment().getId(),
                submission.getAssignment().getTitle(),
                submission.getLearner().getId(),
                submission.getLearner().getName(),
                submission.getSubmissionText(),
                submission.getSubmittedAt(),
                submission.getStatus()
        );
    }
}
