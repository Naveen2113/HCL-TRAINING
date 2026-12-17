package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.grade.CreateGradeRequest;
import com.lms.backend.dto.grade.GradeResponse;
import com.lms.backend.dto.grade.UpdateGradeRequest;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.Grade;
import com.lms.backend.entity.Submission;
import com.lms.backend.entity.enums.SubmissionStatus;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.exception.DuplicateResourceException;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.GradeMapper;
import com.lms.backend.repository.GradeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class GradeService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "marksObtained", "gradedAt");

    private final GradeRepository gradeRepository;
    private final SubmissionService submissionService;
    private final UserService userService;
    private final GradeMapper gradeMapper;
    private final PaginationUtils paginationUtils;

    public GradeService(GradeRepository gradeRepository,
                        SubmissionService submissionService,
                        UserService userService,
                        GradeMapper gradeMapper,
                        PaginationUtils paginationUtils) {
        this.gradeRepository = gradeRepository;
        this.submissionService = submissionService;
        this.userService = userService;
        this.gradeMapper = gradeMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public GradeResponse gradeSubmission(CreateGradeRequest request) {
        Submission submission = submissionService.findSubmissionEntity(request.submissionId());
        AppUser instructor = userService.findUserEntity(request.instructorId());

        if (instructor.getRole() != UserRole.INSTRUCTOR && instructor.getRole() != UserRole.ADMIN) {
            throw new InvalidOperationException("Only INSTRUCTOR or ADMIN users can grade submissions");
        }

        if (gradeRepository.existsBySubmissionId(submission.getId())) {
            throw new DuplicateResourceException("Submission " + submission.getId() + " has already been graded");
        }

        int maxMarks = submission.getAssignment().getMaximumMarks();
        validateMarks(request.marksObtained(), maxMarks);

        Grade grade = new Grade(submission, instructor, request.marksObtained(), request.feedback());
        Grade savedGrade = gradeRepository.save(grade);

        submission.setStatus(SubmissionStatus.GRADED);
        submissionService.saveSubmission(submission);

        return gradeMapper.toResponse(savedGrade);
    }

    public GradeResponse getGradeById(Long id) {
        return gradeMapper.toResponse(findGradeEntity(id));
    }

    public GradeResponse getGradeBySubmissionId(Long submissionId) {
        Grade grade = gradeRepository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", "submissionId", submissionId));
        return gradeMapper.toResponse(grade);
    }

    public PagedResponse<GradeResponse> getGrades(Long instructorId, Long learnerId,
                                                  int page, int size, String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        if (instructorId != null) {
            userService.findUserEntity(instructorId);
        }
        if (learnerId != null) {
            userService.findUserEntity(learnerId);
        }

        Page<Grade> gradePage;
        if (instructorId != null && learnerId != null) {
            gradePage = gradeRepository.findByInstructorIdAndLearnerId(instructorId, learnerId, pageable);
        } else if (instructorId != null) {
            gradePage = gradeRepository.findByInstructorId(instructorId, pageable);
        } else if (learnerId != null) {
            gradePage = gradeRepository.findByLearnerId(learnerId, pageable);
        } else {
            gradePage = gradeRepository.findAll(pageable);
        }
        return PagedResponse.from(gradePage.map(gradeMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public GradeResponse updateGrade(Long id, UpdateGradeRequest request) {
        Grade grade = findGradeEntity(id);
        int maxMarks = grade.getSubmission().getAssignment().getMaximumMarks();
        validateMarks(request.marksObtained(), maxMarks);

        grade.setMarksObtained(request.marksObtained());
        grade.setFeedback(request.feedback());
        return gradeMapper.toResponse(gradeRepository.save(grade));
    }

    @Transactional
    public void deleteGrade(Long id) {
        Grade grade = findGradeEntity(id);
        Submission submission = grade.getSubmission();
        submission.setStatus(SubmissionStatus.SUBMITTED);
        submission.setGrade(null);
        submissionService.saveSubmission(submission);
        gradeRepository.delete(grade);
    }

    private void validateMarks(int marksObtained, int maxMarks) {
        if (marksObtained < 0) {
            throw new InvalidOperationException("Marks obtained cannot be negative");
        }
        if (marksObtained > maxMarks) {
            throw new InvalidOperationException(
                    "Marks obtained (" + marksObtained + ") cannot exceed maximum marks (" + maxMarks + ")");
        }
    }

    private Grade findGradeEntity(Long id) {
        return gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", "id", id));
    }
}
