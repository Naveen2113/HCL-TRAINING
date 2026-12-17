package com.lms.backend.repository;

import com.lms.backend.entity.Lesson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @EntityGraph(attributePaths = {"module", "module.course"})
    @Override
    Page<Lesson> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"module", "module.course"})
    @Override
    Optional<Lesson> findById(Long id);

    @EntityGraph(attributePaths = {"module", "module.course"})
    Page<Lesson> findByModuleId(Long moduleId, Pageable pageable);

    @Query("SELECT COUNT(l) FROM Lesson l WHERE l.module.course.id = :courseId")
    long countLessonsByCourseId(@Param("courseId") Long courseId);
}
