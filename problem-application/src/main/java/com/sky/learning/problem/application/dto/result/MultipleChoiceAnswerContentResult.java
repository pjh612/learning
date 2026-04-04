package com.sky.learning.problem.application.dto.result;

import java.util.List;

public record MultipleChoiceAnswerContentResult(
        List<Integer> answerNumbers
) implements AnswerContentResult {
}
