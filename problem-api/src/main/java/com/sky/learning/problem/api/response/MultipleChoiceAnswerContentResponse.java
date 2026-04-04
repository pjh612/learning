package com.sky.learning.problem.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "MultipleChoiceAnswerContentResponse", description = "객관식 답안")
public record MultipleChoiceAnswerContentResponse(
        @Schema(description = "선택한 정답 번호 목록", example = "[1, 2]")
        List<Integer> answerNumbers
) implements AnswerContentResponse {
}
