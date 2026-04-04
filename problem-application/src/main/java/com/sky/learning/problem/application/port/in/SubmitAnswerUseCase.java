package com.sky.learning.problem.application.port.in;

import com.sky.learning.problem.application.dto.command.SubmitAnswerCommand;
import com.sky.learning.problem.application.dto.result.SubmitAnswerResult;

public interface SubmitAnswerUseCase {

    SubmitAnswerResult submitAnswer(SubmitAnswerCommand command);
}
