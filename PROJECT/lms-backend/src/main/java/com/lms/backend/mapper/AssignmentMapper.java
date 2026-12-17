package com.lms.backend.mapper;

import com.lms.backend.dto.assignment.AssignmentResponse;
import com.lms.backend.dto.assignment.CreateAssignmentRequest;
import com.lms.backend.entity.Assignment;
import com.lms.backend.entity.Course;
import org.springframework.stereotype.Component;

@Component
public class AssignmentMapper {

    public Assignment toEntity(CreateAssignmentRequest request, Course course) {
        return new Assignment(
                course,
                request.title().trim(),
                request.description(),
                request.deadline(),
                request.maximumMarks()
        );
    }

    public AssignmentResponse toResponse(Assignment assignment) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getCourse().getId(),
                assignment.getCourse().getTitle(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDeadline(),
                assignment.getMaximumMarks(),
                assignment.getCreatedAt()
        );
    }
}
