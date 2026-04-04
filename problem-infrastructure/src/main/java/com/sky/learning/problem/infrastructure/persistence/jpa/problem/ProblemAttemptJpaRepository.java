package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProblemAttemptJpaRepository extends JpaRepository<ProblemAttemptEntity, Long> {

    boolean existsByUser_IdAndProblem_Id(Long userId, Long problemId);

    Optional<ProblemAttemptEntity> findByUser_IdAndProblem_Id(Long userId, Long problemId);
}
