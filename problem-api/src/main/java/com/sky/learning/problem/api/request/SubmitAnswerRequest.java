package com.sky.learning.problem.api.request;

import com.sky.learning.problem.application.dto.command.SubmitAnswerCommand;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "SubmitAnswerRequest", description = "문제 제출 요청. 객관식이면 multiple_choice_answers, 주관식이면 subjective_answer를 사용합니다.")
public record SubmitAnswerRequest(
        @Schema(description = "문제 ID", example = "1")
        @NotNull @Positive Long problemId,
        @Schema(description = "사용자 ID", example = "1")
        @NotNull @Positive Long userId,
        @Schema(description = "객관식 선택지 번호 목록", example = "[1, 3]")
        @Size(max = 5) List<@Positive Integer> multipleChoiceAnswers,
        @Schema(description = "주관식 답안", example = "JPA")
        String subjectiveAnswer
) {
    public SubmitAnswerCommand toCommand() {
        return new SubmitAnswerCommand(userId, problemId, multipleChoiceAnswers, subjectiveAnswer);
    }
}
