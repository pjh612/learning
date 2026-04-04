package com.sky.learning.problem.api.response;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.sky.learning.problem.domain.model.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "RandomSubjectiveProblemResponse", description = "랜덤 조회된 주관식 문제")
public record RandomSubjectiveProblemResponse(
        @Schema(description = "문제 ID", example = "3")
        Long problemId,
        @Schema(description = "단원 ID", example = "1")
        Long chapterId,
        @Schema(description = "문제 유형", example = "SUBJECTIVE")
        ProblemType problemType,
        @Schema(description = "문제 내용", example = "영속성 컨텍스트를 한 문장으로 설명하세요.")
        String content,
        @Schema(description = "정답률. 풀이 인원이 30명 미만이면 null", example = "42", nullable = true)
        Integer answerCorrectRate
) implements RandomProblemResponse {
}
