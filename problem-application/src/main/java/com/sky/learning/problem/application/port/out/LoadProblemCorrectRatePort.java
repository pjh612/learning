package com.sky.learning.problem.application.port.out;

import com.sky.learning.problem.application.dto.query.ProblemCorrectRateSummary;

public interface LoadProblemCorrectRatePort {

    ProblemCorrectRateSummary loadProblemCorrectRateSummary(Long problemId);
}
