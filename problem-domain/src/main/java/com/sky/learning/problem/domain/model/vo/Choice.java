package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;

public record Choice(
        int number,
        String content
) {
    public Choice {
        if (number < 1) {
            throw new DomainInvariantViolationException("choiceNumber는 1 이상이어야 합니다.");
        }
        if (content == null || content.isBlank()) {
            throw new DomainInvariantViolationException("choiceContent는 비어 있을 수 없습니다.");
        }
    }
}
