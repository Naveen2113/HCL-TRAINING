package com.example.assignment8.integration;

import com.example.assignment8.model.Student;
import com.example.assignment8.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full Spring Boot integration tests exercising Controller, Service,
 * Repository, and the in-memory H2 database together.
 */
@SpringBootTest
@AutoConfigureMockMvc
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
    }

    @Test
    @DisplayName("Full CRUD lifecycle should persist, compute grades, update, and delete student")
    void fullCrudLifecycle_persistsAndModifiesStudentInH2() throws Exception {
        // Create
        Student newStudent = new Student("Priya", 91);
        MvcResult createResult = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStudent)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Priya"))
                .andExpect(jsonPath("$.marks").value(91))
                .andExpect(jsonPath("$.grade").value("A"))
                .andReturn();

        Student created = objectMapper.readValue(
                createResult.getResponse().getContentAsString(), Student.class);
        Long id = created.getId();

        // Read all
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id));

        // Read by ID
        mockMvc.perform(get("/api/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Priya"))
                .andExpect(jsonPath("$.grade").value("A"));

        // Update
        Student updateRequest = new Student("Priya Nair", 68);
        mockMvc.perform(put("/api/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Priya Nair"))
                .andExpect(jsonPath("$.marks").value(68))
                .andExpect(jsonPath("$.grade").value("C"));

        // Delete
        mockMvc.perform(delete("/api/students/{id}", id))
                .andExpect(status().isNoContent());

        // Confirm deleted
        mockMvc.perform(get("/api/students/{id}", id))
                .andExpect(status().isNotFound());
        assertEquals(0, studentRepository.count());
    }

    @Test
    @DisplayName("POST /api/students with invalid marks should return 400 and not save to DB")
    void createStudent_invalidMarks_returnsBadRequestWithoutPersisting() throws Exception {
        Student invalid = new Student("Rohan", 101);

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Marks must be between 0 and 100. Received: 101"));

        assertEquals(0, studentRepository.count());
    }

    @Test
    @DisplayName("GET, PUT, DELETE on missing student ID should return 404")
    void operations_missingStudentId_returnNotFound() throws Exception {
        Student payload = new Student("Unknown", 55);

        mockMvc.perform(get("/api/students/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found with id: 999"));

        mockMvc.perform(put("/api/students/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found with id: 999"));

        mockMvc.perform(delete("/api/students/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found with id: 999"));
    }
}
