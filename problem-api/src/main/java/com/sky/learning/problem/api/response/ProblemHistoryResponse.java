package com.sky.learning.problem.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.sky.learning.problem.application.dto.result.ProblemHistoryResult;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "ProblemHistoryResponse", description = "풀이 이력 상세 응답")
public record ProblemHistoryResponse(
        @Schema(description = "문제 ID", example = "1")
        Long problemId,
        @Schema(description = "문제 유형", example = "MULTIPLE_CHOICE")
        ProblemType problemType,
        @Schema(description = "채점 결과", example = "CORRECT")
        AnswerStatus answerStatus,
        @Schema(description = "문제 해설", example = "정답은 1번과 2번입니다.")
        String explanation,
        @Schema(description = "문제 정답")
        AnswerContentResponse problemAnswer,
        @Schema(description = "사용자 제출 답안")
        AnswerContentResponse userAnswer,
        @Schema(description = "정답률. 풀이 인원이 30명 미만이면 null", example = "67", nullable = true)
        Integer answerCorrectRate
) {
    public static ProblemHistoryResponse from(ProblemHistoryResult result) {
        return new ProblemHistoryResponse(
                result.problemId(),
                result.problemType(),
                result.answerStatus(),
                result.explanation(),
                AnswerContentResponse.from(result.problemAnswer()),
                AnswerContentResponse.from(result.userAnswer()),
                result.answerCorrectRate()
        );
    }
}
