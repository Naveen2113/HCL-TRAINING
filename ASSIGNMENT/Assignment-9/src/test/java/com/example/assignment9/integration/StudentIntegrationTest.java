package com.example.assignment9.integration;

import com.example.assignment9.filter.CorrelationIdFilter;
import com.example.assignment9.model.Student;
import com.example.assignment9.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full Spring Boot integration tests verifying CRUD flow, SLF4J/Logback output
 * formatting with MDC correlation IDs, log sanitization, MDC cleanup, and safe
 * Spring Boot Actuator endpoint exposure.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(OutputCaptureExtension.class)
class StudentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
        MDC.clear();
    }

    @Test
    @DisplayName("Full CRUD lifecycle should propagate correlation ID in headers and formatted logs")
    void fullCrudLifecycle_logsWithCorrelationIdAndClearsMdc(CapturedOutput output) throws Exception {
        String corrId = "int-flow-101";

        // Create
        Student newStudent = new Student("Priya", 91);
        MvcResult createResult = mockMvc.perform(post("/api/students")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId)
                        .header("Authorization", "Bearer fake-jwt-should-never-appear")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStudent)))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId))
                .andExpect(jsonPath("$.grade").value("A"))
                .andReturn();

        Student created = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), Student.class);
        Long id = created.getId();

        // Read
        mockMvc.perform(get("/api/students/{id}", id)
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId))
                .andExpect(status().isOk())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId))
                .andExpect(jsonPath("$.grade").value("A"));

        // Update
        mockMvc.perform(put("/api/students/{id}", id)
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Student("Priya Nair", 68))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.grade").value("C"));

        // Delete
        mockMvc.perform(delete("/api/students/{id}", id)
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId))
                .andExpect(status().isNoContent());

        assertEquals(0, studentRepository.count());
        assertNull(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));

        String logs = output.getAll();
        assertTrue(logs.contains("[correlationId=" + corrId + "]"));
        assertTrue(logs.contains("INFO"));
        assertTrue(logs.contains("Student created successfully"));
        assertFalse(logs.contains("fake-jwt-should-never-appear"));
    }

    @Test
    @DisplayName("Invalid marks should return 400, emit WARN log with correlation ID, and not persist")
    void createStudent_invalidMarks_logsWarnWithCorrelationId(CapturedOutput output) throws Exception {
        String corrId = "int-warn-202";

        mockMvc.perform(post("/api/students")
                        .header(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Student("Rohan", 120))))
                .andExpect(status().isBadRequest())
                .andExpect(header().string(CorrelationIdFilter.CORRELATION_ID_HEADER, corrId))
                .andExpect(jsonPath("$.correlationId").value(corrId))
                .andExpect(jsonPath("$.error", containsString("Marks must be between 0 and 100")));

        assertEquals(0, studentRepository.count());
        assertNull(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));

        String logs = output.getAll();
        assertTrue(logs.contains("WARN"));
        assertTrue(logs.contains("[correlationId=" + corrId + "]"));
        assertTrue(logs.contains("Invalid marks value"));
    }

    @Test
    @DisplayName("Actuator health, info, and metrics endpoints should be UP and sensitive endpoints hidden")
    void actuatorEndpoints_safeExposureOnly() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(header().exists(CorrelationIdFilter.CORRELATION_ID_HEADER))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components.db.status").value("UP"));

        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.app.name").value("Assignment 9 - Student Management API"));

        mockMvc.perform(get("/actuator/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.names").isArray());

        // Sensitive endpoints must NOT be exposed publicly
        mockMvc.perform(get("/actuator/env")).andExpect(status().isNotFound());
        mockMvc.perform(get("/actuator/heapdump")).andExpect(status().isNotFound());
        mockMvc.perform(get("/actuator/beans")).andExpect(status().isNotFound());
        mockMvc.perform(get("/actuator/configprops")).andExpect(status().isNotFound());
        mockMvc.perform(get("/actuator/threaddump")).andExpect(status().isNotFound());
    }
}
