package com.example.assignment8.controller;

import com.example.assignment8.exception.StudentNotFoundException;
import com.example.assignment8.model.Student;
import com.example.assignment8.service.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web slice tests for StudentController using @WebMvcTest and MockMvc.
 */
@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    @Test
    @DisplayName("POST /api/students should create student and return 201")
    void addStudent_validRequest_returnsCreated() throws Exception {
        // Arrange
        Student request = new Student("Alice", 95);
        Student response = new Student(1L, "Alice", 95, "A");
        when(studentService.addStudent(any(Student.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.marks").value(95))
                .andExpect(jsonPath("$.grade").value("A"));
    }

    @Test
    @DisplayName("POST /api/students with invalid marks should return 400")
    void addStudent_invalidMarks_returnsBadRequest() throws Exception {
        // Arrange
        Student request = new Student("Alice", 105);
        when(studentService.addStudent(any(Student.class)))
                .thenThrow(new IllegalArgumentException("Marks must be between 0 and 100. Received: 105"));

        // Act & Assert
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Marks must be between 0 and 100. Received: 105"));
    }

    @Test
    @DisplayName("GET /api/students should return list of students and 200")
    void getAllStudents_returnsListAndOk() throws Exception {
        // Arrange
        List<Student> students = List.of(
                new Student(1L, "Alice", 90, "A"),
                new Student(2L, "Bob", 72, "C")
        );
        when(studentService.getAllStudents()).thenReturn(students);

        // Act & Assert
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[0].grade").value("A"))
                .andExpect(jsonPath("$[1].name").value("Bob"))
                .andExpect(jsonPath("$[1].grade").value("C"));
    }

    @Test
    @DisplayName("GET /api/students/{id} should return student and 200")
    void getStudentById_existingId_returnsStudent() throws Exception {
        // Arrange
        Student student = new Student(1L, "Alice", 80, "B");
        when(studentService.findStudentById(1L)).thenReturn(student);

        // Act & Assert
        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.marks").value(80))
                .andExpect(jsonPath("$.grade").value("B"));
    }

    @Test
    @DisplayName("GET /api/students/{id} should return 404 when student not found")
    void getStudentById_missingId_returnsNotFound() throws Exception {
        // Arrange
        when(studentService.findStudentById(99L)).thenThrow(new StudentNotFoundException(99L));

        // Act & Assert
        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found with id: 99"));
    }

    @Test
    @DisplayName("PUT /api/students/{id} should update student and return 200")
    void updateStudent_validRequest_returnsUpdatedStudent() throws Exception {
        // Arrange
        Student request = new Student("Alice Updated", 88);
        Student updated = new Student(1L, "Alice Updated", 88, "B");
        when(studentService.updateStudent(eq(1L), any(Student.class))).thenReturn(updated);

        // Act & Assert
        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Alice Updated"))
                .andExpect(jsonPath("$.marks").value(88))
                .andExpect(jsonPath("$.grade").value("B"));
    }

    @Test
    @DisplayName("PUT /api/students/{id} with invalid marks should return 400")
    void updateStudent_invalidMarks_returnsBadRequest() throws Exception {
        // Arrange
        Student request = new Student("Alice", -5);
        when(studentService.updateStudent(eq(1L), any(Student.class)))
                .thenThrow(new IllegalArgumentException("Marks must be between 0 and 100. Received: -5"));

        // Act & Assert
        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Marks must be between 0 and 100. Received: -5"));
    }

    @Test
    @DisplayName("PUT /api/students/{id} for missing student should return 404")
    void updateStudent_missingId_returnsNotFound() throws Exception {
        // Arrange
        Student request = new Student("Ghost", 75);
        when(studentService.updateStudent(eq(99L), any(Student.class)))
                .thenThrow(new StudentNotFoundException(99L));

        // Act & Assert
        mockMvc.perform(put("/api/students/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found with id: 99"));
    }

    @Test
    @DisplayName("DELETE /api/students/{id} should return 204 when deleted")
    void deleteStudent_existingId_returnsNoContent() throws Exception {
        // Arrange
        doNothing().when(studentService).deleteStudent(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/students/{id} should return 404 when student not found")
    void deleteStudent_missingId_returnsNotFound() throws Exception {
        // Arrange
        doThrow(new StudentNotFoundException(99L)).when(studentService).deleteStudent(99L);

        // Act & Assert
        mockMvc.perform(delete("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found with id: 99"));
    }
}
