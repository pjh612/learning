package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.dto.command.GetRandomProblemCommand;
import com.sky.learning.problem.application.ProblemPolicy;
import com.sky.learning.problem.application.port.in.GetRandomProblemUseCase;
import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.application.port.out.LoadProblemCorrectRatePort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.application.dto.result.RandomProblemResult;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NoAvailableProblemException;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.domain.model.Problem;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;

public class GetRandomProblemService implements GetRandomProblemUseCase {

    private final UserChapterValidationPort userChapterValidationPort;
    private final LoadProblemCorrectRatePort loadProblemCorrectRatePort;
    private final ProblemPolicy problemPolicy;
    private final ProblemLoadPort problemLoadPort;
    private final ChapterProgressPort chapterProgressPort;

    public GetRandomProblemService(UserChapterValidationPort userChapterValidationPort,
                                   LoadProblemCorrectRatePort loadProblemCorrectRatePort,
                                   ProblemPolicy problemPolicy,
                                   ProblemLoadPort problemLoadPort,
                                   ChapterProgressPort chapterProgressPort) {
        this.userChapterValidationPort = userChapterValidationPort;
        this.loadProblemCorrectRatePort = loadProblemCorrectRatePort;
        this.problemPolicy = problemPolicy;
        this.problemLoadPort = problemLoadPort;
        this.chapterProgressPort = chapterProgressPort;
    }

    @Override
    @Transactional
    public RandomProblemResult getRandomProblem(GetRandomProblemCommand command) {
        Long chapterId = command.chapterId();
        Long userId = command.userId();
        validateUserAndChapter(userId, chapterId);

        ChapterProgress progress = chapterProgressPort.loadOrCreateChapterProgress(userId, chapterId);
        Long excludedProblemId = progress.lastSkippedProblemId() == null ? null : progress.lastSkippedProblemId().value();
        long availableProblemCount = problemLoadPort.countAvailableProblems(chapterId, userId, excludedProblemId);
        if (availableProblemCount == 0L) {
            throw new NoAvailableProblemException("해당 단원에서 더 이상 제공할 문제가 없습니다.");
        }

        int randomOffset = ThreadLocalRandom.current().nextInt(Math.toIntExact(availableProblemCount));
        Problem problem = problemLoadPort.loadAvailableProblem(chapterId, userId, excludedProblemId, randomOffset)
                .orElseThrow(() -> new NoAvailableProblemException("해당 단원에서 더 이상 제공할 문제가 없습니다."));

        progress.clearLastSkippedProblemId();
        chapterProgressPort.saveChapterProgress(progress);

        return RandomProblemResult.from(problem, calculateCorrectRate(problem.id().value()));
    }

    private void validateUserAndChapter(Long userId, Long chapterId) {
        validateUser(userId);
        if (!userChapterValidationPort.existsChapter(chapterId)) {
            throw new NotFoundException(ErrorCode.CHAPTER_NOT_FOUND, "단원을 찾을 수 없습니다. id=" + chapterId);
        }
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
