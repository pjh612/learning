package com.sky.learning.problem.application.dto.command;

public record SkipProblemCommand(
        Long chapterId,
        Long userId,
        Long problemId
) {
}
