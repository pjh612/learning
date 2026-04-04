package com.sky.learning.problem.domain.model.vo;

import java.util.List;

public record AnswerSubmission(
        List<Integer> multipleChoiceAnswers,
        String subjectiveAnswer
) {

    public AnswerSubmission {
        multipleChoiceAnswers = multipleChoiceAnswers == null ? List.of() : multipleChoiceAnswers.stream().distinct().sorted().toList();
    }
}
