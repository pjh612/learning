package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;

public record ProblemAttemptId(
        UserId userId,
        ProblemId problemId
) {
    public ProblemAttemptId {
        if (userId == null) {
            throw new DomainInvariantViolationException("userId는 비어 있을 수 없습니다.");
        }
        if (problemId == null) {
            throw new DomainInvariantViolationException("problemId는 비어 있을 수 없습니다.");
        }
    }
}
