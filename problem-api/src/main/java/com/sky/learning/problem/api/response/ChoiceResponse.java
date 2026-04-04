package com.sky.learning.problem.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.sky.learning.problem.application.dto.result.ChoiceResult;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "ChoiceResponse", description = "객관식 선택지")
public record ChoiceResponse(
        @Schema(description = "선택지 번호", example = "1")
        Integer choiceNumber,
        @Schema(description = "선택지 내용", example = "영속성 컨텍스트")
        String content
) {
    public static ChoiceResponse from(ChoiceResult result) {
        return new ChoiceResponse(result.choiceNumber(), result.content());
    }
}
