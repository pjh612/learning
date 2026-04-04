package com.sky.learning.problem.application.port.in;

import com.sky.learning.problem.application.dto.command.GetRandomProblemCommand;
import com.sky.learning.problem.application.dto.result.RandomProblemResult;

public interface GetRandomProblemUseCase {

    RandomProblemResult getRandomProblem(GetRandomProblemCommand command);
}
