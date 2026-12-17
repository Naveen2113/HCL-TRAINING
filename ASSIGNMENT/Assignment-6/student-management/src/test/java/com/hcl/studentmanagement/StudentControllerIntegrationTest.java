package com.hcl.studentmanagement;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.studentmanagement.dto.StudentPatchDTO;
import com.hcl.studentmanagement.dto.StudentRequestDTO;
import com.hcl.studentmanagement.entity.Student;
import com.hcl.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    @Test
    void createAndRetrieveStudentFlow_succeeds() throws Exception {
        StudentRequestDTO request = new StudentRequestDTO(
                "Arun Kumar",
                "arun@example.com",
                22,
                "Computer Science",
                "9876543210"
        );

        String responseBody = mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name", is("Arun Kumar")))
                .andExpect(jsonPath("$.email", is("arun@example.com")))
                .andExpect(jsonPath("$.age", is(22)))
                .andExpect(jsonPath("$.department", is("Computer Science")))
                .andExpect(jsonPath("$.phoneNumber", is("9876543210")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long createdId = objectMapper.readTree(responseBody).get("id").asLong();

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email", is("arun@example.com")));

        mockMvc.perform(get("/api/students/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(createdId.intValue())))
                .andExpect(jsonPath("$.name", is("Arun Kumar")));
    }

    @Test
    void updatePatchAndDeleteStudent_succeeds() throws Exception {
        Student saved = studentRepository.save(
                new Student(null, "Arun Kumar", "arun@example.com", 22, "Computer Science", "9876543210")
        );

        StudentRequestDTO putRequest = new StudentRequestDTO(
                "Arun Kumar S",
                "arun.updated@example.com",
                23,
                "Information Technology",
                "9123456789"
        );

        mockMvc.perform(put("/api/students/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(putRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Arun Kumar S")))
                .andExpect(jsonPath("$.email", is("arun.updated@example.com")))
                .andExpect(jsonPath("$.age", is(23)))
                .andExpect(jsonPath("$.department", is("Information Technology")))
                .andExpect(jsonPath("$.phoneNumber", is("9123456789")));

        StudentPatchDTO patchRequest = new StudentPatchDTO();
        patchRequest.setDepartment("Data Science");

        mockMvc.perform(patch("/api/students/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department", is("Data Science")))
                .andExpect(jsonPath("$.name", is("Arun Kumar S")));

        mockMvc.perform(delete("/api/students/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students/{id}", saved.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void createStudent_withInvalidFields_returnsBadRequest() throws Exception {
        StudentRequestDTO invalidRequest = new StudentRequestDTO(
                "",
                "not-an-email",
                15,
                "",
                "123"
        );

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.age").exists())
                .andExpect(jsonPath("$.validationErrors.department").exists())
                .andExpect(jsonPath("$.validationErrors.phoneNumber").exists());
    }

    @Test
    void getNonExistingStudent_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/students/{id}", 999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("999")));
    }

    @Test
    void createStudent_withDuplicateEmail_returnsConflict() throws Exception {
        studentRepository.save(
                new Student(null, "Priya Sharma", "priya@example.com", 21, "Information Technology", "9876543211")
        );

        StudentRequestDTO duplicateRequest = new StudentRequestDTO(
                "Another Priya",
                "priya@example.com",
                22,
                "Computer Science",
                "9876543210"
        );

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("priya@example.com")));
    }

    @Test
    void openApiAndSwaggerUiEndpoints_areAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", is("Student Management REST API")))
                .andExpect(jsonPath("$.info.description", is("REST API for managing student records.")))
                .andExpect(jsonPath("$.info.version", is("1.0.0")))
                .andExpect(jsonPath("$.paths['/api/students']").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}']").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }
}
