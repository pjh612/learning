package com.sky.learning.problem.application.port.in;

import com.sky.learning.problem.application.dto.command.SkipProblemCommand;

public interface SkipProblemUseCase {

    void skipProblem(SkipProblemCommand command);
}
