package com.sky.learning.problem.application.dto.command;

import java.util.List;

public record SubmitAnswerCommand(
        Long userId,
        Long problemId,
        List<Integer> multipleChoiceAnswers,
        String subjectiveAnswer
) {
}
