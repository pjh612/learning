package com.sky.learning.problem.application.dto.result;

import com.sky.learning.problem.domain.model.ProblemType;

import java.util.List;

public record RandomMultipleChoiceProblemResult(
        Long problemId,
        Long chapterId,
        ProblemType problemType,
        String content,
        List<ChoiceResult> choices,
        Integer answerCorrectRate
) implements RandomProblemResult {
}
