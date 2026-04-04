package com.sky.learning.problem.application.port.in;

import com.sky.learning.problem.application.dto.query.GetProblemHistoryQuery;
import com.sky.learning.problem.application.dto.result.ProblemHistoryResult;

public interface GetProblemHistoryUseCase {

    ProblemHistoryResult getProblemHistory(GetProblemHistoryQuery query);
}
