package com.sky.learning.problem.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.sky.learning.problem.application.dto.result.SubmitAnswerResult;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "SubmitAnswerResponse", description = "문제 제출 결과 응답")
public record SubmitAnswerResponse(
        @Schema(description = "문제 ID", example = "1")
        Long problemId,
        @Schema(description = "문제 유형", example = "MULTIPLE_CHOICE")
        ProblemType problemType,
        @Schema(description = "채점 결과", example = "PARTIAL")
        AnswerStatus answerStatus,
        @Schema(description = "문제 해설", example = "1번과 2번이 정답입니다.")
        String explanation,
        @Schema(description = "문제 정답")
        AnswerContentResponse problemAnswer
) {
    public static SubmitAnswerResponse from(SubmitAnswerResult result) {
        return new SubmitAnswerResponse(
                result.problemId(),
                result.problemType(),
                result.answerStatus(),
                result.explanation(),
                AnswerContentResponse.from(result.problemAnswer())
        );
    }
}
