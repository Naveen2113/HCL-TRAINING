package com.lms.backend.repository;

import com.lms.backend.entity.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    @EntityGraph(attributePaths = {"course"})
    @Override
    Page<Assignment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"course"})
    @Override
    Optional<Assignment> findById(Long id);

    @EntityGraph(attributePaths = {"course"})
    Page<Assignment> findByCourseId(Long courseId, Pageable pageable);
}
