package com.lms.backend.repository;

import com.lms.backend.entity.Enrolment;
import com.lms.backend.entity.enums.EnrolmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EnrolmentRepository extends JpaRepository<Enrolment, Long> {

    boolean existsByLearnerIdAndCourseId(Long learnerId, Long courseId);

    boolean existsByLearnerIdAndCourseIdAndStatusNot(Long learnerId, Long courseId, EnrolmentStatus status);

    @EntityGraph(attributePaths = {"learner", "course"})
    @Override
    Page<Enrolment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"learner", "course"})
    @Override
    Optional<Enrolment> findById(Long id);

    @EntityGraph(attributePaths = {"learner", "course"})
    Page<Enrolment> findByLearnerId(Long learnerId, Pageable pageable);

    @EntityGraph(attributePaths = {"learner", "course"})
    Page<Enrolment> findByCourseId(Long courseId, Pageable pageable);

    @EntityGraph(attributePaths = {"learner", "course"})
    Page<Enrolment> findByLearnerIdAndCourseId(Long learnerId, Long courseId, Pageable pageable);
}
