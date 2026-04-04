package com.sky.learning.problem.application.dto.query;

public record ProblemCorrectRateSummary(
        Long problemId,
        long solverCount,
        long correctCount
) {

    public ProblemCorrectRateSummary(Long problemId) {
        this(problemId, 0L, 0L);
    }

    public Integer correctRate(int minimumSolverCount) {
        if (solverCount < minimumSolverCount) {
            return null;
        }
        return Math.toIntExact(Math.round((double) correctCount * 100 / solverCount));
    }
}
