package com.example.assignment9.controller;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.example.assignment9.exception.ServiceOperationException;
import com.example.assignment9.exception.StudentNotFoundException;
import com.example.assignment9.filter.CorrelationIdFilter;
import com.example.assignment9.model.Student;
import com.example.assignment9.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web slice tests for StudentController verifying CRUD endpoints, correlation ID
 * propagation, safe error responses, and absence of sensitive data in logs.
 */
@WebMvcTest(StudentController.class)
@Import(CorrelationIdFilter.class)
@ActiveProfiles("test")
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    private Logger controllerLogger;
    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {
        controllerLogger = (Logger) LoggerFactory.getLogger(StudentController.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        controllerLogger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        controllerLogger.detachAppender(logAppender);
    }

    @Test
    @DisplayName("POST /api/students should create student, return correlation ID, and not log secrets")
    void addStudent_validRequest_returnsCreatedAndHidesSecretsFromLogs() throws Exception {
        Student request = new Student("Alice", 95);
        Student response = new Student(1L, "Alice", 95, "A");
        when(studentService.addStudent(any(Student.class))).thenReturn(response);

        mockMvc.perform(post("/api/students")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-create-1")
                        .header("Authorization", "Bearer mock-secret-jwt-value")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"marks\":95,\"password\":\"secretPass123\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-create-1"))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.grade").value("A"));

        assertFalse(logAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("mock-secret-jwt-value")
                        || event.getFormattedMessage().contains("secretPass123")
                        || event.getFormattedMessage().contains("Authorization")));
    }

    @Test
    @DisplayName("POST /api/students with invalid marks should return 400 and correlationId")
    void addStudent_invalidMarks_returnsBadRequest() throws Exception {
        Student request = new Student("Alice", 105);
        when(studentService.addStudent(any(Student.class)))
                .thenThrow(new IllegalArgumentException("Marks must be between 0 and 100. Received: 105"));

        mockMvc.perform(post("/api/students")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-bad-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-bad-1"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.correlationId").value("corr-bad-1"))
                .andExpect(jsonPath("$.error").value("Marks must be between 0 and 100. Received: 105"));
    }

    @Test
    @DisplayName("Service failure should return safe 500 JSON without exposing internal stack trace or cause")
    void getAllStudents_serviceFailure_returnsSafeInternalError() throws Exception {
        when(studentService.getAllStudents())
                .thenThrow(new ServiceOperationException(
                        "Student operation failed due to an unexpected service error.",
                        new RuntimeException("INTERNAL_DB_SECRET_LEAK")));

        mockMvc.perform(get("/api/students")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-err-1"))
                .andExpect(status().isInternalServerError())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-err-1"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.correlationId").value("corr-err-1"))
                .andExpect(jsonPath("$.error", not(containsString("INTERNAL_DB_SECRET_LEAK"))))
                .andExpect(jsonPath("$.error", not(containsString("RuntimeException"))));
    }

    @Test
    @DisplayName("GET /api/students should return list of students and generated correlation ID header")
    void getAllStudents_returnsListAndGeneratedCorrelationId() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(new Student(1L, "Alice", 90, "A")));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("GET /api/students/{id} should return 404 when missing")
    void getStudentById_missingId_returnsNotFound() throws Exception {
        when(studentService.findStudentById(99L)).thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/api/students/99")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, "corr-404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.correlationId").value("corr-404"))
                .andExpect(jsonPath("$.error").value("Student not found with id: 99"));
    }

    @Test
    @DisplayName("PUT /api/students/{id} should update student and return 200")
    void updateStudent_validRequest_returnsOk() throws Exception {
        Student request = new Student("Alice Updated", 88);
        Student updated = new Student(1L, "Alice Updated", 88, "B");
        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(updated);

        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value("B"));
    }

    @Test
    @DisplayName("DELETE /api/students/{id} should return 204 when deleted")
    void deleteStudent_existingId_returnsNoContent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent())
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER));
    }
}
