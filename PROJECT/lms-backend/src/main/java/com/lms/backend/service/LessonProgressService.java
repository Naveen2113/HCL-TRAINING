package com.lms.backend.service;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.progress.CourseProgressSummaryResponse;
import com.lms.backend.dto.progress.MarkLessonProgressRequest;
import com.lms.backend.dto.progress.ProgressResponse;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.Course;
import com.lms.backend.entity.Lesson;
import com.lms.backend.entity.LessonProgress;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.exception.InvalidOperationException;
import com.lms.backend.mapper.LessonProgressMapper;
import com.lms.backend.repository.LessonProgressRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LessonProgressService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "completed", "completedAt");

    private final LessonProgressRepository lessonProgressRepository;
    private final UserService userService;
    private final CourseService courseService;
    private final LessonService lessonService;
    private final EnrolmentService enrolmentService;
    private final LessonProgressMapper lessonProgressMapper;
    private final PaginationUtils paginationUtils;

    public LessonProgressService(LessonProgressRepository lessonProgressRepository,
                                 UserService userService,
                                 CourseService courseService,
                                 LessonService lessonService,
                                 EnrolmentService enrolmentService,
                                 LessonProgressMapper lessonProgressMapper,
                                 PaginationUtils paginationUtils) {
        this.lessonProgressRepository = lessonProgressRepository;
        this.userService = userService;
        this.courseService = courseService;
        this.lessonService = lessonService;
        this.enrolmentService = enrolmentService;
        this.lessonProgressMapper = lessonProgressMapper;
        this.paginationUtils = paginationUtils;
    }

    public record MarkProgressResult(ProgressResponse response, boolean created) {
    }

    @Transactional
    public ProgressResponse markLessonProgress(MarkLessonProgressRequest request) {
        return markLessonProgressWithOutcome(request).response();
    }

    @Transactional
    public MarkProgressResult markLessonProgressWithOutcome(MarkLessonProgressRequest request) {
        AppUser learner = userService.findUserEntity(request.learnerId());
        if (learner.getRole() != UserRole.LEARNER) {
            throw new InvalidOperationException("Only learners can record lesson progress");
        }

        Lesson lesson = lessonService.findLessonEntity(request.lessonId());
        Course course = lesson.getModule().getCourse();

        if (!enrolmentService.isLearnerEnrolled(learner.getId(), course.getId())) {
            throw new InvalidOperationException(
                    "Learner " + learner.getId() + " must be enrolled in course " + course.getId() + " before tracking progress");
        }

        var existingProgress = lessonProgressRepository.findByLearnerIdAndLessonId(learner.getId(), lesson.getId());
        boolean created = existingProgress.isEmpty();
        LessonProgress progress = existingProgress
                .orElseGet(() -> new LessonProgress(learner, course, lesson, false, null));

        boolean completed = Boolean.TRUE.equals(request.completed());
        progress.setCompleted(completed);
        progress.setCompletedAt(completed ? LocalDateTime.now() : null);

        return new MarkProgressResult(lessonProgressMapper.toResponse(lessonProgressRepository.save(progress)), created);
    }

    public CourseProgressSummaryResponse getCourseProgressSummary(Long learnerId, Long courseId) {
        AppUser learner = userService.findUserEntity(learnerId);
        Course course = courseService.findCourseEntity(courseId);

        if (!enrolmentService.isLearnerEnrolled(learnerId, courseId)) {
            throw new InvalidOperationException(
                    "Learner " + learnerId + " is not enrolled in course " + courseId);
        }

        long totalLessons = lessonService.countLessonsByCourseId(courseId);
        long completedLessons = lessonProgressRepository.countByLearnerIdAndCourseIdAndCompletedTrue(learnerId, courseId);

        double progressPercentage = (totalLessons == 0)
                ? 0.0
                : Math.round(((double) completedLessons / totalLessons) * 10000.0) / 100.0;

        return new CourseProgressSummaryResponse(
                learner.getId(),
                learner.getName(),
                course.getId(),
                course.getTitle(),
                completedLessons,
                totalLessons,
                progressPercentage
        );
    }

    public PagedResponse<ProgressResponse> getProgressRecords(Long learnerId, Long courseId,
                                                              int page, int size, String sortBy, String direction) {
        userService.findUserEntity(learnerId);
        Pageable pageable = paginationUtils.createPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS);
        Page<LessonProgress> progressPage;
        if (courseId != null) {
            courseService.findCourseEntity(courseId);
            progressPage = lessonProgressRepository.findByLearnerIdAndCourseId(learnerId, courseId, pageable);
        } else {
            progressPage = lessonProgressRepository.findByLearnerId(learnerId, pageable);
        }
        return PagedResponse.from(progressPage.map(lessonProgressMapper::toResponse), sortBy, direction);
    }
}
