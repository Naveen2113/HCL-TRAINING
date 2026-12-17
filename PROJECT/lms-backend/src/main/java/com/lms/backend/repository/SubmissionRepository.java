package com.lms.backend.repository;

import com.lms.backend.entity.Submission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    boolean existsByAssignmentIdAndLearnerId(Long assignmentId, Long learnerId);

    @EntityGraph(attributePaths = {"assignment", "learner"})
    @Override
    Page<Submission> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"assignment", "learner"})
    @Override
    Optional<Submission> findById(Long id);

    @EntityGraph(attributePaths = {"assignment", "learner"})
    Page<Submission> findByAssignmentId(Long assignmentId, Pageable pageable);

    @EntityGraph(attributePaths = {"assignment", "learner"})
    Page<Submission> findByLearnerId(Long learnerId, Pageable pageable);

    @EntityGraph(attributePaths = {"assignment", "learner"})
    Page<Submission> findByAssignmentIdAndLearnerId(Long assignmentId, Long learnerId, Pageable pageable);
}
