package com.sky.learning.problem.application.dto.result;

import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.Problem;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.domain.model.SubjectiveProblem;

public sealed interface RandomProblemResult permits RandomMultipleChoiceProblemResult, RandomSubjectiveProblemResult {

    Long problemId();

    Long chapterId();

    ProblemType problemType();

    String content();

    Integer answerCorrectRate();

    static RandomProblemResult from(Problem problem, Integer answerCorrectRate) {
        return switch (problem) {
            case MultipleChoiceProblem multipleChoiceProblem -> new RandomMultipleChoiceProblemResult(
                    multipleChoiceProblem.id().value(),
                    multipleChoiceProblem.chapterId().value(),
                    multipleChoiceProblem.problemType(),
                    multipleChoiceProblem.content(),
                    multipleChoiceProblem.choices().stream()
                            .map(choice -> new ChoiceResult(choice.number(), choice.content()))
                            .toList(),
                    answerCorrectRate
            );
            case SubjectiveProblem subjectiveProblem -> new RandomSubjectiveProblemResult(
                    subjectiveProblem.id().value(),
                    subjectiveProblem.chapterId().value(),
                    subjectiveProblem.problemType(),
                    subjectiveProblem.content(),
                    answerCorrectRate
            );
        };
    }
}
