package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;

public record ProblemId(Long value) {

    public ProblemId {
        if (value == null || value < 1L) {
            throw new DomainInvariantViolationException("problemId는 1 이상이어야 합니다.");
        }
    }
}
