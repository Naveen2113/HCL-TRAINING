package com.lms.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.backend.controller.AssignmentController;
import com.lms.backend.controller.CourseController;
import com.lms.backend.controller.CourseModuleController;
import com.lms.backend.controller.EnrolmentController;
import com.lms.backend.controller.GradeController;
import com.lms.backend.controller.LessonController;
import com.lms.backend.controller.LessonProgressController;
import com.lms.backend.controller.SubmissionController;
import com.lms.backend.controller.UserController;
import com.lms.backend.dto.PagedResponse;
import com.lms.backend.dto.assignment.AssignmentResponse;
import com.lms.backend.dto.assignment.UpdateAssignmentRequest;
import com.lms.backend.dto.course.CourseResponse;
import com.lms.backend.dto.enrolment.EnrolmentResponse;
import com.lms.backend.dto.grade.GradeResponse;
import com.lms.backend.dto.progress.MarkLessonProgressRequest;
import com.lms.backend.dto.progress.ProgressResponse;
import com.lms.backend.dto.submission.SubmissionResponse;
import com.lms.backend.dto.user.CreateUserRequest;
import com.lms.backend.dto.user.UserResponse;
import com.lms.backend.entity.enums.UserRole;
import com.lms.backend.exception.DuplicateResourceException;
import com.lms.backend.exception.GlobalExceptionHandler;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.service.AssignmentService;
import com.lms.backend.service.CourseModuleService;
import com.lms.backend.service.CourseService;
import com.lms.backend.service.EnrolmentService;
import com.lms.backend.service.GradeService;
import com.lms.backend.service.LessonProgressService;
import com.lms.backend.service.LessonService;
import com.lms.backend.service.SubmissionService;
import com.lms.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        UserController.class,
        CourseController.class,
        CourseModuleController.class,
        LessonController.class,
        EnrolmentController.class,
        LessonProgressController.class,
        AssignmentController.class,
        SubmissionController.class,
        GradeController.class
})
@Import(GlobalExceptionHandler.class)
class RestApiAndValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;
    @MockitoBean
    private CourseService courseService;
    @MockitoBean
    private CourseModuleService courseModuleService;
    @MockitoBean
    private LessonService lessonService;
    @MockitoBean
    private EnrolmentService enrolmentService;
    @MockitoBean
    private LessonProgressService lessonProgressService;
    @MockitoBean
    private AssignmentService assignmentService;
    @MockitoBean
    private SubmissionService submissionService;
    @MockitoBean
    private GradeService gradeService;

    @Test
    void createUser_returns201WithLocationHeader() throws Exception {
        UserResponse response = new UserResponse(10L, "Alice", "alice@example.com", UserRole.LEARNER,
                LocalDateTime.now(), LocalDateTime.now());
        when(userService.createUser(any())).thenReturn(response);

        CreateUserRequest request = new CreateUserRequest("Alice", "alice@example.com", "secret123", UserRole.LEARNER);
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/users/10"))
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void createUser_invalidBody_returns400ProblemDetailWithValidationErrors() throws Exception {
        CreateUserRequest request = new CreateUserRequest("", "not-an-email", "123", null);
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists())
                .andExpect(jsonPath("$.validationErrors.role").exists());
    }

    @Test
    void patchUser_whitespaceName_returns400ValidationError() throws Exception {
        mockMvc.perform(patch("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.validationErrors.name").exists());
    }

    @Test
    void getUserById_negativeId_returns400ConstraintViolation() throws Exception {
        mockMvc.perform(get("/api/v1/users/0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Constraint Violation"))
                .andExpect(jsonPath("$.validationErrors.id").exists());
    }

    @Test
    void getUserById_notFound_returns404ProblemDetail() throws Exception {
        when(userService.getUserById(99L)).thenThrow(new ResourceNotFoundException("User", "id", 99L));

        mockMvc.perform(get("/api/v1/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/99"));
    }

    @Test
    void createUser_duplicateEmail_returns409ProblemDetail() throws Exception {
        when(userService.createUser(any())).thenThrow(new DuplicateResourceException("Duplicate email"));
        CreateUserRequest request = new CreateUserRequest("Alice", "alice@example.com", "secret123", UserRole.LEARNER);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Resource Conflict"));
    }

    @Test
    void wrongHttpMethod_returns405InsteadOf500() throws Exception {
        mockMvc.perform(post("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void unsupportedMediaType_returns415InsteadOf500() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void unknownRoute_returns404InsteadOf500() throws Exception {
        mockMvc.perform(get("/api/v1/nonexistent"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void unexpectedException_returns500ProblemDetail() throws Exception {
        when(userService.getUserById(1L)).thenThrow(new RuntimeException("boom"));

        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value("An unexpected internal server error occurred"));
    }

    @Test
    void getCourses_passesCombinedFiltersToService() throws Exception {
        PagedResponse<CourseResponse> emptyPage = new PagedResponse<>(List.of(), 0, 10, 0, 0, true, true, "title", "asc");
        when(courseService.getCourses(eq(true), eq(5L), eq("Java"), eq(0), eq(10), eq("title"), eq("asc")))
                .thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/courses")
                        .param("publishedOnly", "true")
                        .param("instructorId", "5")
                        .param("category", "Java"))
                .andExpect(status().isOk());

        verify(courseService).getCourses(true, 5L, "Java", 0, 10, "title", "asc");
    }

    @Test
    void getEnrolments_passesBothFiltersToService() throws Exception {
        PagedResponse<EnrolmentResponse> emptyPage = new PagedResponse<>(List.of(), 0, 10, 0, 0, true, true, "enrolledAt", "desc");
        when(enrolmentService.getEnrolments(1L, 2L, 0, 10, "enrolledAt", "desc")).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/enrolments")
                        .param("learnerId", "1")
                        .param("courseId", "2"))
                .andExpect(status().isOk());

        verify(enrolmentService).getEnrolments(1L, 2L, 0, 10, "enrolledAt", "desc");
    }

    @Test
    void getSubmissions_passesBothFiltersToService() throws Exception {
        PagedResponse<SubmissionResponse> emptyPage = new PagedResponse<>(List.of(), 0, 10, 0, 0, true, true, "submittedAt", "desc");
        when(submissionService.getSubmissions(3L, 4L, 0, 10, "submittedAt", "desc")).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/submissions")
                        .param("assignmentId", "3")
                        .param("learnerId", "4"))
                .andExpect(status().isOk());

        verify(submissionService).getSubmissions(3L, 4L, 0, 10, "submittedAt", "desc");
    }

    @Test
    void getGrades_passesBothFiltersToService() throws Exception {
        PagedResponse<GradeResponse> emptyPage = new PagedResponse<>(List.of(), 0, 10, 0, 0, true, true, "gradedAt", "desc");
        when(gradeService.getGrades(6L, 7L, 0, 10, "gradedAt", "desc")).thenReturn(emptyPage);

        mockMvc.perform(get("/api/v1/grades")
                        .param("instructorId", "6")
                        .param("learnerId", "7"))
                .andExpect(status().isOk());

        verify(gradeService).getGrades(6L, 7L, 0, 10, "gradedAt", "desc");
    }

    @Test
    void progressPostAndPut_return201OnCreateAnd200OnUpdateOrPut() throws Exception {
        ProgressResponse progress = new ProgressResponse(1L, 2L, "Learner", 3L, "Course", 4L, "Lesson", true, LocalDateTime.now());
        when(lessonProgressService.markLessonProgressWithOutcome(any()))
                .thenReturn(new LessonProgressService.MarkProgressResult(progress, true))
                .thenReturn(new LessonProgressService.MarkProgressResult(progress, false));
        when(lessonProgressService.markLessonProgress(any())).thenReturn(progress);

        MarkLessonProgressRequest request = new MarkLessonProgressRequest(2L, 4L, true);
        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/api/v1/progress").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/progress?learnerId=2&courseId=3"));

        mockMvc.perform(post("/api/v1/progress").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/progress").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
    }

    @Test
    void updateAssignment_allowsPastDeadline() throws Exception {
        LocalDateTime pastDeadline = LocalDateTime.now().minusDays(2);
        AssignmentResponse response = new AssignmentResponse(1L, 10L, "Course", "Updated", "Desc", pastDeadline, 100, LocalDateTime.now());
        when(assignmentService.updateAssignment(eq(1L), any())).thenReturn(response);

        UpdateAssignmentRequest request = new UpdateAssignmentRequest("Updated", "Desc", pastDeadline, 100);
        mockMvc.perform(put("/api/v1/assignments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"));
    }
}
