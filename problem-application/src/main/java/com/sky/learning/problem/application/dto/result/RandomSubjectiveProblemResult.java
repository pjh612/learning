package com.sky.learning.problem.application.dto.result;

import com.sky.learning.problem.domain.model.ProblemType;

public record RandomSubjectiveProblemResult(
        Long problemId,
        Long chapterId,
        ProblemType problemType,
        String content,
        Integer answerCorrectRate
) implements RandomProblemResult {
}
