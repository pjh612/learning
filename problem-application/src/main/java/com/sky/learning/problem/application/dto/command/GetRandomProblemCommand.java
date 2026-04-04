package com.sky.learning.problem.application.dto.command;

public record GetRandomProblemCommand(
        Long chapterId,
        Long userId
) {
}
