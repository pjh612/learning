package com.sky.learning.problem.application.port.out;

import com.sky.learning.problem.domain.model.ProblemAttempt;

import java.util.Optional;

public interface ProblemAttemptPort {

    Optional<ProblemAttempt> loadProblemAttempt(Long userId, Long problemId);

    boolean existsProblemAttempt(Long userId, Long problemId);

    void saveProblemAttempt(ProblemAttempt problemAttempt);
}
