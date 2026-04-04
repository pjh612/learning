package com.sky.learning.problem.application.dto.query;

public record GetProblemHistoryQuery(
        Long userId,
        Long problemId
) {
}
