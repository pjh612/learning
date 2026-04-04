package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.dto.command.SkipProblemCommand;
import com.sky.learning.problem.application.port.in.SkipProblemUseCase;
import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.common.exception.ConflictException;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import org.springframework.transaction.annotation.Transactional;

public class SkipProblemService implements SkipProblemUseCase {

    private final UserChapterValidationPort userChapterValidationPort;
    private final ProblemLoadPort problemLoadPort;
    private final ProblemAttemptPort problemAttemptPort;
    private final ChapterProgressPort chapterProgressPort;

    public SkipProblemService(UserChapterValidationPort userChapterValidationPort, ProblemLoadPort problemLoadPort,
                              ProblemAttemptPort problemAttemptPort, ChapterProgressPort chapterProgressPort) {
        this.userChapterValidationPort = userChapterValidationPort;
        this.problemLoadPort = problemLoadPort;
        this.problemAttemptPort = problemAttemptPort;
        this.chapterProgressPort = chapterProgressPort;
    }

    @Override
    @Transactional
    public void skipProblem(SkipProblemCommand command) {
        Long chapterId = command.chapterId();
        Long userId = command.userId();
        Long problemId = command.problemId();
        validateUserAndChapter(userId, chapterId);
        if (!problemLoadPort.existsProblemInChapter(chapterId, problemId)) {
            throw new NotFoundException(ErrorCode.PROBLEM_NOT_FOUND, "문제를 찾을 수 없습니다. chapterId=" + chapterId + ", problemId=" + problemId);
        }
        if (problemAttemptPort.existsProblemAttempt(userId, problemId)) {
            throw new ConflictException(ErrorCode.PROBLEM_ALREADY_SUBMITTED, "이미 제출한 문제는 건너뛸 수 없습니다.");
        }

        ChapterProgress progress = chapterProgressPort.loadOrCreateChapterProgress(userId, chapterId);
        progress.skip(new ProblemId(problemId));
        chapterProgressPort.saveChapterProgress(progress);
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
}
