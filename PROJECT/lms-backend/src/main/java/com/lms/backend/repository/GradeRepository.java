package com.lms.backend.repository;

import com.lms.backend.entity.Grade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    boolean existsBySubmissionId(Long submissionId);

    @EntityGraph(attributePaths = {"submission", "submission.assignment", "submission.learner", "instructor"})
    @Override
    Page<Grade> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"submission", "submission.assignment", "submission.learner", "instructor"})
    @Override
    Optional<Grade> findById(Long id);

    @EntityGraph(attributePaths = {"submission", "submission.assignment", "submission.learner", "instructor"})
    Optional<Grade> findBySubmissionId(Long submissionId);

    @EntityGraph(attributePaths = {"submission", "submission.assignment", "submission.learner", "instructor"})
    Page<Grade> findByInstructorId(Long instructorId, Pageable pageable);

    @EntityGraph(attributePaths = {"submission", "submission.assignment", "submission.learner", "instructor"})
    @Query("SELECT g FROM Grade g WHERE g.submission.learner.id = :learnerId")
    Page<Grade> findByLearnerId(@Param("learnerId") Long learnerId, Pageable pageable);

    @EntityGraph(attributePaths = {"submission", "submission.assignment", "submission.learner", "instructor"})
    @Query("SELECT g FROM Grade g WHERE g.instructor.id = :instructorId AND g.submission.learner.id = :learnerId")
    Page<Grade> findByInstructorIdAndLearnerId(@Param("instructorId") Long instructorId,
                                               @Param("learnerId") Long learnerId,
                                               Pageable pageable);
}
