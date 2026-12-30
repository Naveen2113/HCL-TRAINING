package com.example.assignment9.service;

import com.example.assignment9.exception.ServiceOperationException;
import com.example.assignment9.exception.StudentNotFoundException;
import com.example.assignment9.model.Student;
import com.example.assignment9.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer containing student management logic, grade calculation rules,
 * and structured SLF4J logging with safe identifiers only.
 */
@Service
public class StudentService {

    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private static final int MIN_MARKS = 0;
    private static final int MAX_MARKS = 100;
    private static final int PASS_MARKS = 50;
    private static final int GRADE_B_MIN = 75;
    private static final int GRADE_A_MIN = 90;

    private static final String GENERIC_SERVICE_ERROR_MESSAGE =
            "Student operation failed due to an unexpected service error.";

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    /**
     * Calculates the letter grade for the given marks.
     *
     * @param marks student marks between 0 and 100 inclusive
     * @return letter grade ("A", "B", "C", or "F")
     */
    public String calculateGrade(int marks) {
        validateMarks(marks);
        String grade;
        if (marks >= GRADE_A_MIN) {
            grade = "A";
        } else if (marks >= GRADE_B_MIN) {
            grade = "B";
        } else if (marks >= PASS_MARKS) {
            grade = "C";
        } else {
            grade = "F";
        }
        logger.debug("Calculated grade {} for marks={}", grade, marks);
        return grade;
    }

    /**
     * Checks whether the given marks represent a passing score (50 or above).
     *
     * @param marks student marks between 0 and 100 inclusive
     * @return true if passing, false otherwise
     */
    public boolean isPassing(int marks) {
        validateMarks(marks);
        boolean passing = marks >= PASS_MARKS;
        logger.debug("Evaluated passing status={} for marks={}", passing, marks);
        return passing;
    }

    /**
     * Validates that marks are within the allowed range of 0 to 100.
     *
     * @param marks value to validate
     */
    public void validateMarks(int marks) {
        if (marks < MIN_MARKS || marks > MAX_MARKS) {
            logger.warn("Student validation failed: Invalid marks value ({}). Allowed range is {} to {}",
                    marks, MIN_MARKS, MAX_MARKS);
            throw new IllegalArgumentException(
                    "Marks must be between " + MIN_MARKS + " and " + MAX_MARKS + ". Received: " + marks);
        }
    }

    /**
     * Adds a new student after validating input and computing the grade.
     *
     * @param student student details to save
     * @return saved student with generated ID and calculated grade
     */
    public Student addStudent(Student student) {
        validateStudent(student);
        student.setId(null);
        student.setName(student.getName().trim());
        student.setGrade(calculateGrade(student.getMarks()));

        try {
            Student saved = studentRepository.save(student);
            logger.info("Student created successfully: studentId={}, grade={}", saved.getId(), saved.getGrade());
            return saved;
        } catch (RuntimeException ex) {
            throw logAndWrapServiceFailure("addStudent", null, ex);
        }
    }

    /**
     * Finds a student by ID.
     *
     * @param id student identifier
     * @return matching student
     * @throws StudentNotFoundException if no student exists with the given ID
     */
    public Student findStudentById(Long id) {
        logger.debug("Looking up student by studentId={}", id);
        try {
            return studentRepository.findById(id)
                    .orElseThrow(() -> {
                        logger.warn("Student lookup failed: studentId={} not found", id);
                        return new StudentNotFoundException(id);
                    });
        } catch (StudentNotFoundException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw logAndWrapServiceFailure("findStudentById", id, ex);
        }
    }

    /**
     * Returns all stored students.
     *
     * @return list of students
     */
    public List<Student> getAllStudents() {
        logger.debug("Retrieving all student records");
        try {
            List<Student> students = studentRepository.findAll();
            logger.info("Retrieved {} student record(s)", students.size());
            return students;
        } catch (RuntimeException ex) {
            throw logAndWrapServiceFailure("getAllStudents", null, ex);
        }
    }

    /**
     * Updates an existing student's name, marks, and recalculated grade.
     *
     * @param id             ID of the student to update
     * @param updatedDetails new student details
     * @return updated student
     * @throws StudentNotFoundException if no student exists with the given ID
     */
    public Student updateStudent(Long id, Student updatedDetails) {
        validateStudent(updatedDetails);
        Student existing = findStudentById(id);
        existing.setName(updatedDetails.getName().trim());
        existing.setMarks(updatedDetails.getMarks());
        existing.setGrade(calculateGrade(updatedDetails.getMarks()));

        try {
            Student saved = studentRepository.save(existing);
            logger.info("Student updated successfully: studentId={}, grade={}", saved.getId(), saved.getGrade());
            return saved;
        } catch (RuntimeException ex) {
            throw logAndWrapServiceFailure("updateStudent", id, ex);
        }
    }

    /**
     * Deletes a student by ID.
     *
     * @param id ID of the student to delete
     * @throws StudentNotFoundException if no student exists with the given ID
     */
    public void deleteStudent(Long id) {
        try {
            if (!studentRepository.existsById(id)) {
                logger.warn("Student delete failed: studentId={} not found", id);
                throw new StudentNotFoundException(id);
            }
            studentRepository.deleteById(id);
            logger.info("Student deleted successfully: studentId={}", id);
        } catch (StudentNotFoundException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw logAndWrapServiceFailure("deleteStudent", id, ex);
        }
    }

    private void validateStudent(Student student) {
        if (student == null) {
            logger.warn("Student validation failed: Student payload must not be null");
            throw new IllegalArgumentException("Student details must not be null.");
        }
        if (student.getName() == null || student.getName().isBlank()) {
            logger.warn("Student validation failed: Student name must not be empty");
            throw new IllegalArgumentException("Student name must not be empty.");
        }
        validateMarks(student.getMarks());
    }

    /**
     * Logs unexpected service/persistence failures once at ERROR level and wraps
     * them in a safe exception so internal details are never leaked to clients.
     */
    private ServiceOperationException logAndWrapServiceFailure(String operation, Long studentId, RuntimeException ex) {
        if (studentId != null) {
            logger.error("Student operation failed due to an unexpected service error: operation={}, studentId={}, errorType={}",
                    operation, studentId, ex.getClass().getSimpleName(), ex);
        } else {
            logger.error("Student operation failed due to an unexpected service error: operation={}, errorType={}",
                    operation, ex.getClass().getSimpleName(), ex);
        }
        return new ServiceOperationException(GENERIC_SERVICE_ERROR_MESSAGE, ex);
    }
}
