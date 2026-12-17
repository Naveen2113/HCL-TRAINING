package com.hcl.studentmanagement.config;

import com.hcl.studentmanagement.entity.Student;
import com.hcl.studentmanagement.repository.StudentRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Seeds a few initial student records on startup when the database is empty.
 * Excluded from the "test" profile so automated tests run against a clean state.
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;

    public DataInitializer(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {
        List<Student> initialStudents = List.of(
                new Student(null, "Priya Sharma", "priya@example.com", 21, "Information Technology", "9876543211"),
                new Student(null, "Karthik Raj", "karthik@example.com", 23, "Electronics", "9876543212"),
                new Student(null, "Meena Sundaram", "meena@example.com", 20, "Mechanical Engineering", "9876543213")
        );

        for (Student student : initialStudents) {
            if (!studentRepository.existsByEmailIgnoreCase(student.getEmail())) {
                studentRepository.save(student);
            }
        }
    }
}
