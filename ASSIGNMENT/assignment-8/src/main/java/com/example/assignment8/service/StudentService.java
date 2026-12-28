package com.example.assignment8.service;

import com.example.assignment8.exception.StudentNotFoundException;
import com.example.assignment8.model.Student;
import com.example.assignment8.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer containing student management logic and grade calculation rules.
 */
@Service
public class StudentService {

    private static final int MIN_MARKS = 0;
    private static final int MAX_MARKS = 100;
    private static final int PASS_MARKS = 50;
    private static final int GRADE_B_MIN = 75;
    private static final int GRADE_A_MIN = 90;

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
        if (marks >= GRADE_A_MIN) {
            return "A";
        }
        if (marks >= GRADE_B_MIN) {
            return "B";
        }
        if (marks >= PASS_MARKS) {
            return "C";
        }
        return "F";
    }

    /**
     * Checks whether the given marks represent a passing score (50 or above).
     *
     * @param marks student marks between 0 and 100 inclusive
     * @return true if passing, false otherwise
     */
    public boolean isPassing(int marks) {
        validateMarks(marks);
        return marks >= PASS_MARKS;
    }

    /**
     * Validates that marks are within the allowed range of 0 to 100.
     *
     * @param marks value to validate
     */
    public void validateMarks(int marks) {
        if (marks < MIN_MARKS || marks > MAX_MARKS) {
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
        return studentRepository.save(student);
    }

    /**
     * Finds a student by ID.
     *
     * @param id student identifier
     * @return matching student
     * @throws StudentNotFoundException if no student exists with the given ID
     */
    public Student findStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    /**
     * Returns all stored students.
     *
     * @return list of students
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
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
        return studentRepository.save(existing);
    }

    /**
     * Deletes a student by ID.
     *
     * @param id ID of the student to delete
     * @throws StudentNotFoundException if no student exists with the given ID
     */
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
    }

    private void validateStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student details must not be null.");
        }
        if (student.getName() == null || student.getName().isBlank()) {
            throw new IllegalArgumentException("Student name must not be empty.");
        }
        validateMarks(student.getMarks());
    }
}
