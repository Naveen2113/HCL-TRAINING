package com.example.assignment10.srp;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of {@link StudentRepository} for the SRP demonstration.
 *
 * <p>Reason to change: only when the storage mechanism changes.
 */
@Repository("srpStudentRepository")
public class InMemoryStudentRepository implements StudentRepository {

    private final Map<String, StudentRecord> storage = new ConcurrentHashMap<>();

    @Override
    public StudentRecord save(StudentRecord student) {
        String key = student.email().trim().toLowerCase();
        StudentRecord normalized = new StudentRecord(
                student.name().trim(),
                student.email().trim(),
                student.marks()
        );
        storage.put(key, normalized);
        return normalized;
    }

    @Override
    public Optional<StudentRecord> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(email.trim().toLowerCase()));
    }

    @Override
    public List<StudentRecord> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }
}
