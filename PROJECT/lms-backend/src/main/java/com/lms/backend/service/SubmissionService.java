package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.submission.CreateSubmissionRequest;
import com.lms.backend.dto.submission.SubmissionResponse;
import com.lms.backend.dto.submission.UpdateSubmissionRequest;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.Assignment;
import com.lms.backend.entity.Submission;
import com.lms.backend.entity.enums.SubmissionStatus;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.exception.DuplicateResourceException;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.SubmissionMapper;
import com.lms.backend.repository.SubmissionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class SubmissionService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "submittedAt", "status");

    private final SubmissionRepository submissionRepository;
    private final AssignmentService assignmentService;
    private final UserService userService;
    private final EnrolmentService enrolmentService;
    private final SubmissionMapper submissionMapper;
    private final PaginationUtils paginationUtils;

    public SubmissionService(SubmissionRepository submissionRepository,
                             AssignmentService assignmentService,
                             UserService userService,
                             EnrolmentService enrolmentService,
                             SubmissionMapper submissionMapper,
                             PaginationUtils paginationUtils) {
        this.submissionRepository = submissionRepository;
        this.assignmentService = assignmentService;
        this.userService = userService;
        this.enrolmentService = enrolmentService;
        this.submissionMapper = submissionMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public SubmissionResponse submitAssignment(CreateSubmissionRequest request) {
        Assignment assignment = assignmentService.findAssignmentEntity(request.assignmentId());
        AppUser learner = userService.findUserEntity(request.learnerId());

        if (learner.getRole() != UserRole.LEARNER) {
            throw new InvalidOperationException("Only learners can submit assignments");
        }

        if (!enrolmentService.isLearnerEnrolled(learner.getId(), assignment.getCourse().getId())) {
            throw new InvalidOperationException(
                    "Learner " + learner.getId() + " must be enrolled in course "
                            + assignment.getCourse().getId() + " to submit this assignment");
        }

        if (LocalDateTime.now().isAfter(assignment.getDeadline())) {
            throw new InvalidOperationException("Late submission rejected: assignment deadline has passed");
        }

        if (submissionRepository.existsByAssignmentIdAndLearnerId(assignment.getId(), learner.getId())) {
            throw new DuplicateResourceException(
                    "Learner " + learner.getId() + " has already submitted assignment " + assignment.getId());
        }

        Submission submission = new Submission(
                assignment,
                learner,
                request.submissionText(),
                SubmissionStatus.SUBMITTED
        );
        return submissionMapper.toResponse(submissionRepository.save(submission));
    }

    public SubmissionResponse getSubmissionById(Long id) {
        return submissionMapper.toResponse(findSubmissionEntity(id));
    }

    public PagedResponse<SubmissionResponse> getSubmissions(Long assignmentId, Long learnerId,
                                                            int page, int size, String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        if (assignmentId != null) {
            assignmentService.findAssignmentEntity(assignmentId);
        }
        if (learnerId != null) {
            userService.findUserEntity(learnerId);
        }

        Page<Submission> submissionPage;
        if (assignmentId != null && learnerId != null) {
            submissionPage = submissionRepository.findByAssignmentIdAndLearnerId(assignmentId, learnerId, pageable);
        } else if (assignmentId != null) {
            submissionPage = submissionRepository.findByAssignmentId(assignmentId, pageable);
        } else if (learnerId != null) {
            submissionPage = submissionRepository.findByLearnerId(learnerId, pageable);
        } else {
            submissionPage = submissionRepository.findAll(pageable);
        }
        return PagedResponse.from(submissionPage.map(submissionMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public SubmissionResponse updateSubmission(Long id, UpdateSubmissionRequest request) {
        Submission submission = findSubmissionEntity(id);
        if (submission.getStatus() == SubmissionStatus.GRADED) {
            throw new InvalidOperationException("Cannot update a submission that has already been graded");
        }
        if (LocalDateTime.now().isAfter(submission.getAssignment().getDeadline())) {
            throw new InvalidOperationException("Late update rejected: assignment deadline has passed");
        }
        submission.setSubmissionText(request.submissionText());
        return submissionMapper.toResponse(submissionRepository.save(submission));
    }

    @Transactional
    public void deleteSubmission(Long id) {
        Submission submission = findSubmissionEntity(id);
        submissionRepository.delete(submission);
    }

    public Submission findSubmissionEntity(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission", "id", id));
    }

    @Transactional
    public Submission saveSubmission(Submission submission) {
        return submissionRepository.save(submission);
    }
}
