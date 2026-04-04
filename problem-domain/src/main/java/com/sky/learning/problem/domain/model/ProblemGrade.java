package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.model.vo.AnswerContent;
import com.sky.learning.problem.domain.model.vo.ProblemId;

public record ProblemGrade(
        ProblemId problemId,
        AnswerStatus answerStatus,
        String explanation,
        AnswerContent problemAnswer
) {
    public ProblemGrade {
        if (problemId == null) {
            throw new DomainInvariantViolationException("problemId는 비어 있을 수 없습니다.");
        }
        if (answerStatus == null) {
            throw new DomainInvariantViolationException("answerStatus는 비어 있을 수 없습니다.");
        }
        if (explanation == null || explanation.isBlank()) {
            throw new DomainInvariantViolationException("explanation은 비어 있을 수 없습니다.");
        }
        if (problemAnswer == null) {
            throw new DomainInvariantViolationException("problemAnswer는 비어 있을 수 없습니다.");
        }
    }
}
