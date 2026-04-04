package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.ProblemPolicy;
import com.sky.learning.problem.application.dto.query.GetProblemHistoryQuery;
import com.sky.learning.problem.application.port.in.GetProblemHistoryUseCase;
import com.sky.learning.problem.application.port.out.LoadProblemCorrectRatePort;
import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.application.dto.result.AnswerContentResult;
import com.sky.learning.problem.application.dto.result.ProblemHistoryResult;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.Problem;
import com.sky.learning.problem.domain.model.ProblemAttempt;
import org.springframework.transaction.annotation.Transactional;

public class GetProblemHistoryService implements GetProblemHistoryUseCase {

    private final UserChapterValidationPort userChapterValidationPort;
    private final LoadProblemCorrectRatePort loadProblemCorrectRatePort;
    private final ProblemPolicy problemPolicy;
    private final ProblemLoadPort problemLoadPort;
    private final ProblemAttemptPort problemAttemptPort;

    public GetProblemHistoryService(UserChapterValidationPort userChapterValidationPort,
                                    LoadProblemCorrectRatePort loadProblemCorrectRatePort,
                                    ProblemPolicy problemPolicy,
                                    ProblemLoadPort problemLoadPort,
                                    ProblemAttemptPort problemAttemptPort) {
        this.userChapterValidationPort = userChapterValidationPort;
        this.loadProblemCorrectRatePort = loadProblemCorrectRatePort;
        this.problemPolicy = problemPolicy;
        this.problemLoadPort = problemLoadPort;
        this.problemAttemptPort = problemAttemptPort;
    }

    @Override
    @Transactional(readOnly = true)
    public ProblemHistoryResult getProblemHistory(GetProblemHistoryQuery query) {
        Long userId = query.userId();
        Long problemId = query.problemId();
        validateUser(userId);

        Problem problem = problemLoadPort.loadProblem(problemId);
        ProblemAttempt problemAttempt = problemAttemptPort.loadProblemAttempt(userId, problemId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.PROBLEM_HISTORY_NOT_FOUND, "해당 문제에 대한 풀이 이력이 없습니다."));

        return new ProblemHistoryResult(
                problem.id().value(),
                problem.problemType(),
                problemAttempt.answerStatus(),
                problem.explanation(),
                AnswerContentResult.from(problem.correctAnswer()),
                AnswerContentResult.from(problemAttempt.userAnswer().content()),
                calculateCorrectRate(problem.id().value())
        );
    }

    private void validateUser(Long userId) {
        if (!userChapterValidationPort.existsUser(userId)) {
            throw new NotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다. id=" + userId);
        }
    }

    private Integer calculateCorrectRate(Long problemId) {
        return loadProblemCorrectRatePort.loadProblemCorrectRateSummary(problemId)
                .correctRate(problemPolicy.minSolverCountForRate());
    }
}
