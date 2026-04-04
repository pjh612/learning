package com.sky.learning.problem.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.random-problem")
public record ProblemProperties(
        int minSolverCountForRate
) {
}
