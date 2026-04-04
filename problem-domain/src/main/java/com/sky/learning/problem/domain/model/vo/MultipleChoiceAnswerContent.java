package com.sky.learning.problem.domain.model.vo;

import java.util.List;

public record MultipleChoiceAnswerContent(
        List<Integer> answerNumbers
) implements AnswerContent {

    public MultipleChoiceAnswerContent {
        answerNumbers = answerNumbers == null ? List.of() : answerNumbers.stream().distinct().sorted().toList();
    }
}
