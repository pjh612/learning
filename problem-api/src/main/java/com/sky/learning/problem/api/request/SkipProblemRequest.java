package com.sky.learning.problem.api.request;

import com.sky.learning.problem.application.dto.command.SkipProblemCommand;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
@Schema(name = "SkipProblemRequest", description = "문제 스킵 요청")
public record SkipProblemRequest(
        @Schema(description = "단원 ID", example = "1")
        @NotNull @Positive Long chapterId,
        @Schema(description = "사용자 ID", example = "1")
        @NotNull @Positive Long userId,
        @Schema(description = "건너뛸 문제 ID", example = "10")
        @NotNull @Positive Long problemId
) {
    public SkipProblemCommand toCommand() {
        return new SkipProblemCommand(chapterId, userId, problemId);
    }
}
