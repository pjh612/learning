package com.sky.learning.problem.api.response;

import com.sky.learning.problem.application.dto.result.RandomMultipleChoiceProblemResult;
import com.sky.learning.problem.application.dto.result.RandomProblemResult;
import com.sky.learning.problem.application.dto.result.RandomSubjectiveProblemResult;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        name = "RandomProblemResponse",
        description = "랜덤 조회된 문제",
        oneOf = {RandomMultipleChoiceProblemResponse.class, RandomSubjectiveProblemResponse.class}
)
public sealed interface RandomProblemResponse permits RandomMultipleChoiceProblemResponse, RandomSubjectiveProblemResponse {

    static RandomProblemResponse from(RandomProblemResult result) {
        return switch (result) {
            case RandomMultipleChoiceProblemResult multipleChoiceResult -> new RandomMultipleChoiceProblemResponse(
                    multipleChoiceResult.problemId(),
                    multipleChoiceResult.chapterId(),
                    multipleChoiceResult.problemType(),
                    multipleChoiceResult.content(),
                    multipleChoiceResult.choices().stream().map(ChoiceResponse::from).toList(),
                    multipleChoiceResult.answerCorrectRate()
            );
            case RandomSubjectiveProblemResult subjectiveResult -> new RandomSubjectiveProblemResponse(
                    subjectiveResult.problemId(),
                    subjectiveResult.chapterId(),
                    subjectiveResult.problemType(),
                    subjectiveResult.content(),
                    subjectiveResult.answerCorrectRate()
            );
        };
    }
}
