package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.enrolment.CreateEnrolmentRequest;
import com.lms.backend.dto.enrolment.EnrolmentResponse;
import com.lms.backend.dto.enrolment.UpdateEnrolmentStatusRequest;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.Course;
import com.lms.backend.entity.Enrolment;
import com.lms.backend.entity.enums.EnrolmentStatus;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.exception.DuplicateResourceException;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.EnrolmentMapper;
import com.lms.backend.repository.EnrolmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional(readOnly = true)
public class EnrolmentService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "status", "enrolledAt");

    private final EnrolmentRepository enrolmentRepository;
    private final UserService userService;
    private final CourseService courseService;
    private final EnrolmentMapper enrolmentMapper;
    private final PaginationUtils paginationUtils;

    public EnrolmentService(EnrolmentRepository enrolmentRepository,
                            UserService userService,
                            CourseService courseService,
                            EnrolmentMapper enrolmentMapper,
                            PaginationUtils paginationUtils) {
        this.enrolmentRepository = enrolmentRepository;
        this.userService = userService;
        this.courseService = courseService;
        this.enrolmentMapper = enrolmentMapper;
        this.paginationUtils = paginationUtils;
    }

    @Transactional
    public EnrolmentResponse enrolLearner(CreateEnrolmentRequest request) {
        AppUser learner = userService.findUserEntity(request.learnerId());
        if (learner.getRole() != UserRole.LEARNER) {
            throw new InvalidOperationException("Only users with LEARNER role can enrol in a course");
        }

        Course course = courseService.findCourseEntity(request.courseId());
        if (!course.isPublished()) {
            throw new InvalidOperationException("Cannot enrol in an unpublished course");
        }

        if (enrolmentRepository.existsByLearnerIdAndCourseId(learner.getId(), course.getId())) {
            throw new DuplicateResourceException(
                    "Learner " + learner.getId() + " is already enrolled in course " + course.getId());
        }

        Enrolment saved = enrolmentRepository.save(new Enrolment(learner, course, EnrolmentStatus.ACTIVE));
        return enrolmentMapper.toResponse(saved);
    }

    public EnrolmentResponse getEnrolmentById(Long id) {
        return enrolmentMapper.toResponse(findEnrolmentEntity(id));
    }

    public PagedResponse<EnrolmentResponse> getEnrolments(Long learnerId, Long courseId,
                                                          int page, int size, String sortBy, String direction) {
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        if (learnerId != null) {
            userService.findUserEntity(learnerId);
        }
        if (courseId != null) {
            courseService.findCourseEntity(courseId);
        }

        Page<Enrolment> enrolmentPage;
        if (learnerId != null && courseId != null) {
            enrolmentPage = enrolmentRepository.findByLearnerIdAndCourseId(learnerId, courseId, pageable);
        } else if (learnerId != null) {
            enrolmentPage = enrolmentRepository.findByLearnerId(learnerId, pageable);
        } else if (courseId != null) {
            enrolmentPage = enrolmentRepository.findByCourseId(courseId, pageable);
        } else {
            enrolmentPage = enrolmentRepository.findAll(pageable);
        }
        return PagedResponse.from(enrolmentPage.map(enrolmentMapper::toResponse), sortBy, direction);
    }

    @Transactional
    public EnrolmentResponse updateEnrolmentStatus(Long id, UpdateEnrolmentStatusRequest request) {
        Enrolment enrolment = findEnrolmentEntity(id);
        enrolment.setStatus(request.status());
        return enrolmentMapper.toResponse(enrolmentRepository.save(enrolment));
    }

    @Transactional
    public void deleteEnrolment(Long id) {
        Enrolment enrolment = findEnrolmentEntity(id);
        enrolmentRepository.delete(enrolment);
    }

    public boolean isLearnerEnrolled(Long learnerId, Long courseId) {
        return enrolmentRepository.existsByLearnerIdAndCourseIdAndStatusNot(
                learnerId, courseId, EnrolmentStatus.DROPPED);
    }

    public Enrolment findEnrolmentEntity(Long id) {
        return enrolmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrolment", "id", id));
    }
}
