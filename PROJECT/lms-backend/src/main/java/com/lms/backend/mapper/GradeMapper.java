package com.lms.backend.mapper;

import com.lms.backend.dto.grade.GradeResponse;
import com.lms.backend.entity.Grade;
import org.springframework.stereotype.Component;

@Component
public class GradeMapper {

    public GradeResponse toResponse(Grade grade) {
        return new GradeResponse(
                grade.getId(),
                grade.getSubmission().getId(),
                grade.getSubmission().getAssignment().getId(),
                grade.getSubmission().getAssignment().getTitle(),
                grade.getSubmission().getLearner().getId(),
                grade.getSubmission().getLearner().getName(),
                grade.getInstructor().getId(),
                grade.getInstructor().getName(),
                grade.getMarksObtained(),
                grade.getSubmission().getAssignment().getMaximumMarks(),
                grade.getFeedback(),
                grade.getGradedAt()
        );
    }
}
