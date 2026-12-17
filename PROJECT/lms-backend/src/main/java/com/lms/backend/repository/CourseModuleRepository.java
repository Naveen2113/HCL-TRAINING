package com.lms.backend.repository;

import com.lms.backend.entity.CourseModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {

    @EntityGraph(attributePaths = {"course"})
    @Override
    Page<CourseModule> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"course"})
    @Override
    Optional<CourseModule> findById(Long id);

    @EntityGraph(attributePaths = {"course"})
    Page<CourseModule> findByCourseId(Long courseId, Pageable pageable);
}
