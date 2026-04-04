package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;

public record UserId(Long value) {

    public UserId {
        if (value == null || value < 1L) {
            throw new DomainInvariantViolationException("userId는 1 이상이어야 합니다.");
        }
    }
}
