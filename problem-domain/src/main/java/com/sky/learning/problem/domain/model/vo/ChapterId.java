package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;

public record ChapterId(Long value) {

    public ChapterId {
        if (value == null || value < 1L) {
            throw new DomainInvariantViolationException("chapterId는 1 이상이어야 합니다.");
        }
    }
}
