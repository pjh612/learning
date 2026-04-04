package com.sky.learning.problem.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "SubjectiveAnswerContentResponse", description = "주관식 답안")
public record SubjectiveAnswerContentResponse(
        @Schema(description = "주관식 답안 텍스트", example = "영속성 컨텍스트는 엔티티를 관리하는 1차 캐시이다.")
        String answerText
) implements AnswerContentResponse {
}
