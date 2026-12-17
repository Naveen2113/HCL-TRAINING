package com.lms.backend.repository;

import com.lms.backend.entity.LessonProgress;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    @EntityGraph(attributePaths = {"learner", "course", "lesson"})
    Optional<LessonProgress> findByLearnerIdAndLessonId(Long learnerId, Long lessonId);

    boolean existsByLearnerIdAndLessonId(Long learnerId, Long lessonId);

    @EntityGraph(attributePaths = {"learner", "course", "lesson"})
    Page<LessonProgress> findByLearnerIdAndCourseId(Long learnerId, Long courseId, Pageable pageable);

    @EntityGraph(attributePaths = {"learner", "course", "lesson"})
    Page<LessonProgress> findByLearnerId(Long learnerId, Pageable pageable);

    long countByLearnerIdAndCourseIdAndCompletedTrue(Long learnerId, Long courseId);
}
