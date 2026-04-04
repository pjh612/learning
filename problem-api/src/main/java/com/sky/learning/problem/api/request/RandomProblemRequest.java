package com.sky.learning.problem.api.request;

import com.sky.learning.problem.application.dto.command.GetRandomProblemCommand;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "RandomProblemRequest", description = "랜덤 문제 조회 요청")
public record RandomProblemRequest(
        @Schema(description = "단원 ID", example = "1")
        @NotNull @Positive Long chapterId,
        @Schema(description = "사용자 ID", example = "1")
        @NotNull @Positive Long userId
) {
    public GetRandomProblemCommand toCommand() {
        return new GetRandomProblemCommand(chapterId, userId);
    }
}
