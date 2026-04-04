package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.dto.command.SubmitAnswerCommand;
import com.sky.learning.problem.application.port.in.SubmitAnswerUseCase;
import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.RecordProblemStatisticsPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.application.dto.result.AnswerContentResult;
import com.sky.learning.problem.application.dto.result.SubmitAnswerResult;
import com.sky.learning.problem.common.exception.ConflictException;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.domain.model.ProblemAttempt;
import com.sky.learning.problem.domain.model.Problem;
import com.sky.learning.problem.domain.model.vo.AnswerSubmission;
import com.sky.learning.problem.domain.model.vo.UserId;
import com.sky.learning.problem.domain.model.vo.UserAnswer;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
public class SubmitAnswerService implements SubmitAnswerUseCase {

    private final UserChapterValidationPort userChapterValidationPort;
    private final ProblemLoadPort problemLoadPort;
    private final ProblemAttemptPort problemAttemptPort;
    private final ChapterProgressPort chapterProgressPort;
    private final RecordProblemStatisticsPort recordProblemStatisticsPort;

    public SubmitAnswerService(UserChapterValidationPort userChapterValidationPort, ProblemLoadPort problemLoadPort,
                               ProblemAttemptPort problemAttemptPort, ChapterProgressPort chapterProgressPort,
                               RecordProblemStatisticsPort recordProblemStatisticsPort) {
        this.userChapterValidationPort = userChapterValidationPort;
        this.problemLoadPort = problemLoadPort;
        this.problemAttemptPort = problemAttemptPort;
        this.chapterProgressPort = chapterProgressPort;
        this.recordProblemStatisticsPort = recordProblemStatisticsPort;
    }

    @Override
    @Transactional
    public SubmitAnswerResult submitAnswer(SubmitAnswerCommand command) {
        Long userId = command.userId();
        Long problemId = command.problemId();
        validateUser(userId);

        Problem problem = problemLoadPort.loadProblem(problemId);
        if (problemAttemptPort.existsProblemAttempt(userId, problemId)) {
            throw new ConflictException(ErrorCode.PROBLEM_ALREADY_SUBMITTED, "이미 제출한 문제입니다.");
        }

        UserAnswer userAnswer = problem.createUserAnswer(new AnswerSubmission(command.multipleChoiceAnswers(), command.subjectiveAnswer()));
        ProblemAttempt.Submission submission = ProblemAttempt.submit(new UserId(userId), problem, userAnswer, LocalDateTime.now());
        ProblemAttempt problemAttempt = submission.attempt();

        problemAttemptPort.saveProblemAttempt(problemAttempt);
        recordProblemStatisticsPort.recordSubmissionStatistics(problemId, problemAttempt.answerStatus());

        ChapterProgress progress = chapterProgressPort.loadOrCreateChapterProgress(userId, problem.chapterId().value());
        progress.clearLastSkippedProblemId();
        chapterProgressPort.saveChapterProgress(progress);

        return new SubmitAnswerResult(
                problem.id().value(),
                problem.problemType(),
                submission.grade().answerStatus(),
                submission.grade().explanation(),
                AnswerContentResult.from(submission.grade().problemAnswer())
        );
    }

    private void validateUser(Long userId) {
        if (!userChapterValidationPort.existsUser(userId)) {
            throw new NotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다. id=" + userId);
        }
    }
}
