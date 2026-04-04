package com.sky.learning.problem.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.sky.learning.problem.domain.model.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "RandomMultipleChoiceProblemResponse", description = "랜덤 조회된 객관식 문제")
public record RandomMultipleChoiceProblemResponse(
        @Schema(description = "문제 ID", example = "1")
        Long problemId,
        @Schema(description = "단원 ID", example = "1")
        Long chapterId,
        @Schema(description = "문제 유형", example = "MULTIPLE_CHOICE")
        ProblemType problemType,
        @Schema(description = "문제 내용", example = "JPA의 영속성 컨텍스트 특징으로 옳은 것은?")
        String content,
        @Schema(description = "객관식 선택지 목록")
        List<ChoiceResponse> choices,
        @Schema(description = "정답률. 풀이 인원이 30명 미만이면 null", example = "67", nullable = true)
        Integer answerCorrectRate
) implements RandomProblemResponse {
}
