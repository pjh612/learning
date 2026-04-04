package com.sky.learning.problem.application.port.out;

import com.sky.learning.problem.domain.model.Problem;

import java.util.Optional;

public interface ProblemLoadPort {

    Problem loadProblem(Long problemId);

    boolean existsProblemInChapter(Long chapterId, Long problemId);

    long countAvailableProblems(Long chapterId, Long userId, Long excludedProblemId);

    Optional<Problem> loadAvailableProblem(Long chapterId, Long userId, Long excludedProblemId, int offset);
}
