package com.example.assignment9.controller;

import com.example.assignment9.model.Student;
import com.example.assignment9.service.StudentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for managing students.
 *
 * <p>Logs high-level request events without logging raw request bodies,
 * Authorization headers, credentials, tokens, or unnecessary personal data.</p>
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {

    private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<Student> addStudent(@RequestBody Student student) {
        logger.info("Incoming request received: action=createStudent");
        Student created = studentService.addStudent(student);
        logger.debug("Completed createStudent request: studentId={}", created.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        logger.info("Incoming request received: action=getAllStudents");
        List<Student> students = studentService.getAllStudents();
        logger.debug("Completed getAllStudents request: count={}", students.size());
        return ResponseEntity.ok(students);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        logger.info("Incoming request received: action=getStudentById, studentId={}", id);
        Student student = studentService.findStudentById(id);
        logger.debug("Completed getStudentById request: studentId={}", student.getId());
        return ResponseEntity.ok(student);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student student) {
        logger.info("Incoming request received: action=updateStudent, studentId={}", id);
        Student updated = studentService.updateStudent(id, student);
        logger.debug("Completed updateStudent request: studentId={}", updated.getId());
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        logger.info("Incoming request received: action=deleteStudent, studentId={}", id);
        studentService.deleteStudent(id);
        logger.debug("Completed deleteStudent request: studentId={}", id);
        return ResponseEntity.noContent().build();
    }
}
