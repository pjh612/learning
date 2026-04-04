package com.sky.learning.problem.application.dto.result;

import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ProblemType;

public record ProblemHistoryResult(
        Long problemId,
        ProblemType problemType,
        AnswerStatus answerStatus,
        String explanation,
        AnswerContentResult problemAnswer,
        AnswerContentResult userAnswer,
        Integer answerCorrectRate
) {
}
