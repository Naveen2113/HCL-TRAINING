package com.lms.backend;

import com.lms.backend.config.PaginationUtils;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.course.CourseResponse;
import com.lms.backend.dto.enrolment.EnrolmentResponse;
import com.lms.backend.dto.grade.GradeResponse;
import com.lms.backend.dto.submission.SubmissionResponse;
import com.lms.backend.entity.AppUser;
import com.lms.backend.entity.Assignment;
import com.lms.backend.entity.Course;
import com.lms.backend.entity.Enrolment;
import com.lms.backend.entity.Grade;
import com.lms.backend.entity.Submission;
import com.lms.backend.entity.enums.EnrolmentStatus;
import com.lms.backend.entity.enums.SubmissionStatus;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.mapper.CourseMapper;
import com.lms.backend.mapper.EnrolmentMapper;
import com.lms.backend.mapper.GradeMapper;
import com.lms.backend.mapper.SubmissionMapper;
import com.lms.backend.repository.CourseRepository;
import com.lms.backend.repository.EnrolmentRepository;
import com.lms.backend.repository.GradeRepository;
import com.lms.backend.repository.SubmissionRepository;
import com.lms.backend.service.AssignmentService;
import com.lms.backend.service.CourseService;
import com.lms.backend.service.EnrolmentService;
import com.lms.backend.service.GradeService;
import com.lms.backend.service.SubmissionService;
import com.lms.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceFiltersAndLayerTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private EnrolmentRepository enrolmentRepository;
    @Mock
    private SubmissionRepository submissionRepository;
    @Mock
    private GradeRepository gradeRepository;
    @Mock
    private UserService userService;
    @Mock
    private AssignmentService assignmentService;

    private final PaginationUtils paginationUtils = new PaginationUtils();

    @Test
    void courseService_combinedFilters_usesSpecification() {
        CourseService courseService = new CourseService(courseRepository, userService, new CourseMapper(), paginationUtils);
        AppUser instructor = new AppUser("Prof", "prof@example.com", "pw", UserRole.INSTRUCTOR);
        instructor.setId(5L);
        Course course = new Course("Java 17", "Desc", "Java", instructor, true);
        course.setId(1L);

        when(userService.findUserEntity(5L)).thenReturn(instructor);
        when(courseRepository.findAll(ArgumentMatchers.<Specification<Course>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(course)));

        PagedResponse<CourseResponse> result = courseService.getCourses(true, 5L, "Java", 0, 10, "title", "asc");

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).title()).isEqualTo("Java 17");
        verify(userService).findUserEntity(5L);
        verify(courseRepository).findAll(ArgumentMatchers.<Specification<Course>>any(), any(Pageable.class));
    }

    @Test
    void enrolmentService_combinedFiltersAndDroppedCheck() {
        CourseService courseService = new CourseService(courseRepository, userService, new CourseMapper(), paginationUtils);
        EnrolmentService enrolmentService = new EnrolmentService(
                enrolmentRepository, userService, courseService, new EnrolmentMapper(), paginationUtils);

        AppUser learner = new AppUser("Student", "student@example.com", "pw", UserRole.LEARNER);
        learner.setId(1L);
        AppUser instructor = new AppUser("Prof", "prof@example.com", "pw", UserRole.INSTRUCTOR);
        instructor.setId(5L);
        Course course = new Course("Java", "Desc", "CS", instructor, true);
        course.setId(2L);
        Enrolment enrolment = new Enrolment(learner, course, EnrolmentStatus.ACTIVE);
        enrolment.setId(10L);

        when(userService.findUserEntity(1L)).thenReturn(learner);
        when(courseRepository.findById(2L)).thenReturn(java.util.Optional.of(course));
        when(enrolmentRepository.findByLearnerIdAndCourseId(eq(1L), eq(2L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(enrolment)));
        when(enrolmentRepository.existsByLearnerIdAndCourseIdAndStatusNot(1L, 2L, EnrolmentStatus.DROPPED))
                .thenReturn(false);

        PagedResponse<EnrolmentResponse> result = enrolmentService.getEnrolments(1L, 2L, 0, 10, "enrolledAt", "desc");

        assertThat(result.content()).hasSize(1);
        assertThat(enrolmentService.isLearnerEnrolled(1L, 2L)).isFalse();
        verify(enrolmentRepository).findByLearnerIdAndCourseId(eq(1L), eq(2L), any(Pageable.class));
    }

    @Test
    void submissionService_combinedFilters_usesCombinedRepositoryMethod() {
        CourseService courseService = new CourseService(courseRepository, userService, new CourseMapper(), paginationUtils);
        EnrolmentService enrolmentService = new EnrolmentService(
                enrolmentRepository, userService, courseService, new EnrolmentMapper(), paginationUtils);
        SubmissionService submissionService = new SubmissionService(
                submissionRepository, assignmentService, userService, enrolmentService, new SubmissionMapper(), paginationUtils);

        AppUser learner = new AppUser("Student", "student@example.com", "pw", UserRole.LEARNER);
        learner.setId(4L);
        AppUser instructor = new AppUser("Prof", "prof@example.com", "pw", UserRole.INSTRUCTOR);
        Course course = new Course("Java", "Desc", "CS", instructor, true);
        Assignment assignment = new Assignment(course, "HW1", "Desc", LocalDateTime.now().plusDays(1), 100);
        assignment.setId(3L);
        Submission submission = new Submission(assignment, learner, "Answer", SubmissionStatus.SUBMITTED);
        submission.setId(20L);

        when(assignmentService.findAssignmentEntity(3L)).thenReturn(assignment);
        when(userService.findUserEntity(4L)).thenReturn(learner);
        when(submissionRepository.findByAssignmentIdAndLearnerId(eq(3L), eq(4L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(submission)));

        PagedResponse<SubmissionResponse> result = submissionService.getSubmissions(3L, 4L, 0, 10, "submittedAt", "desc");

        assertThat(result.content()).hasSize(1);
        verify(submissionRepository).findByAssignmentIdAndLearnerId(eq(3L), eq(4L), any(Pageable.class));
    }

    @Test
    void gradeService_combinedFilters_usesCombinedRepositoryMethod() {
        CourseService courseService = new CourseService(courseRepository, userService, new CourseMapper(), paginationUtils);
        EnrolmentService enrolmentService = new EnrolmentService(
                enrolmentRepository, userService, courseService, new EnrolmentMapper(), paginationUtils);
        SubmissionService submissionService = new SubmissionService(
                submissionRepository, assignmentService, userService, enrolmentService, new SubmissionMapper(), paginationUtils);
        GradeService gradeService = new GradeService(
                gradeRepository, submissionService, userService, new GradeMapper(), paginationUtils);

        AppUser instructor = new AppUser("Prof", "prof@example.com", "pw", UserRole.INSTRUCTOR);
        instructor.setId(6L);
        AppUser learner = new AppUser("Student", "student@example.com", "pw", UserRole.LEARNER);
        learner.setId(7L);
        Course course = new Course("Java", "Desc", "CS", instructor, true);
        Assignment assignment = new Assignment(course, "HW1", "Desc", LocalDateTime.now().plusDays(1), 100);
        Submission submission = new Submission(assignment, learner, "Answer", SubmissionStatus.GRADED);
        submission.setId(30L);
        Grade grade = new Grade(submission, instructor, 90, "Good");
        grade.setId(40L);

        when(userService.findUserEntity(6L)).thenReturn(instructor);
        when(userService.findUserEntity(7L)).thenReturn(learner);
        when(gradeRepository.findByInstructorIdAndLearnerId(eq(6L), eq(7L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(grade)));

        PagedResponse<GradeResponse> result = gradeService.getGrades(6L, 7L, 0, 10, "gradedAt", "desc");

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).marksObtained()).isEqualTo(90);
        verify(gradeRepository).findByInstructorIdAndLearnerId(eq(6L), eq(7L), any(Pageable.class));
    }
}
