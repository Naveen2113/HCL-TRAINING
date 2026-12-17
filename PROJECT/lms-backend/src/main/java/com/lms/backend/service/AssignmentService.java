package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.assignment.AssignmentResponse;
import com.lms.backend.dto.assignment.CreateAssignmentRequest;
import com.lms.backend.dto.assignment.UpdateAssignmentRequest;
import com.lms.backend.entity.Assignment;
import com.lms.backend.entity.Course;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.AssignmentMapper;
import com.lms.backend.repository.AssignmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class AssignmentService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "deadline", "maximumMarks", "createdAt");

    private final AssignmentRepository assignmentRepository;
    private final CourseService courseService;
    private final AssignmentMapper assignmentMapper;
    private final PaginationUtils paginationUtils;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             CourseService courseService,
                             AssignmentMapper assignmentMapper,
                             PaginationUtils paginationUtils) {
        this.assignmentRepository = assignmentRepository;
        this.courseService = courseService;
        this.assignmentMapper = assignmentMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public AssignmentResponse createAssignment(CreateAssignmentRequest request) {
        Course course = courseService.findCourseEntity(request.courseId());
        Assignment saved = assignmentRepository.save(assignmentMapper.toEntity(request, course));
        return assignmentMapper.toResponse(saved);
    }

    public AssignmentResponse getAssignmentById(Long id) {
        return assignmentMapper.toResponse(findAssignmentEntity(id));
    }

    public PagedResponse<AssignmentResponse> getAssignments(Long courseId, int page, int size,
                                                            String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        Page<Assignment> assignmentPage;
        if (courseId != null) {
            courseService.findCourseEntity(courseId);
            assignmentPage = assignmentRepository.findByCourseId(courseId, pageable);
        } else {
            assignmentPage = assignmentRepository.findAll(pageable);
        }
        return PagedResponse.from(assignmentPage.map(assignmentMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public AssignmentResponse updateAssignment(Long id, UpdateAssignmentRequest request) {
        Assignment assignment = findAssignmentEntity(id);
        assignment.setTitle(request.title().trim());
        assignment.setDescription(request.description());
        assignment.setDeadline(request.deadline());
        assignment.setMaximumMarks(request.maximumMarks());
        return assignmentMapper.toResponse(assignmentRepository.save(assignment));
    }

    @Transactional
    public void deleteAssignment(Long id) {
        Assignment assignment = findAssignmentEntity(id);
        assignmentRepository.delete(assignment);
    }

    public Assignment findAssignmentEntity(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment", "id", id));
    }
}
