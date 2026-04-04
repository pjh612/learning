package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.ProblemPolicy;
import com.sky.learning.problem.application.dto.command.GetRandomProblemCommand;
import com.sky.learning.problem.application.dto.query.ProblemCorrectRateSummary;
import com.sky.learning.problem.application.dto.result.RandomMultipleChoiceProblemResult;
import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.application.port.out.LoadProblemCorrectRatePort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NoAvailableProblemException;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.Choice;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class GetRandomProblemServiceTest {

    @Test
    @DisplayName("랜덤 문제 조회는 직전 스킵 문제를 제외해 문제를 조회하고 진행 상태를 초기화한다")
    void shouldLoadRandomProblemExcludingLastSkippedAndClearProgress() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        LoadProblemCorrectRatePort correctRatePort = mock(LoadProblemCorrectRatePort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ChapterProgressPort chapterProgressPort = mock(ChapterProgressPort.class);
        GetRandomProblemService service = new GetRandomProblemService(
                validationPort,
                correctRatePort,
                new ProblemPolicy(30),
                problemLoadPort,
                chapterProgressPort
        );

        ChapterProgress progress = new ChapterProgress(new UserId(2L), new ChapterId(1L), new ProblemId(99L));
        MultipleChoiceProblem problem = multipleChoiceProblem(10L, 1L, List.of(1, 2));

        given(validationPort.existsUser(2L)).willReturn(true);
        given(validationPort.existsChapter(1L)).willReturn(true);
        given(chapterProgressPort.loadOrCreateChapterProgress(2L, 1L)).willReturn(progress);
        given(problemLoadPort.countAvailableProblems(1L, 2L, 99L)).willReturn(1L);
        given(problemLoadPort.loadAvailableProblem(1L, 2L, 99L, 0)).willReturn(Optional.of(problem));
        given(correctRatePort.loadProblemCorrectRateSummary(10L)).willReturn(new ProblemCorrectRateSummary(10L, 30L, 20L));

        RandomMultipleChoiceProblemResult result =
                (RandomMultipleChoiceProblemResult) service.getRandomProblem(new GetRandomProblemCommand(1L, 2L));

        assertThat(result.problemId()).isEqualTo(10L);
        assertThat(result.chapterId()).isEqualTo(1L);
        assertThat(result.problemType()).isEqualTo(ProblemType.MULTIPLE_CHOICE);
        assertThat(result.answerCorrectRate()).isEqualTo(67);
        assertThat(progress.lastSkippedProblemId()).isNull();

        verify(problemLoadPort).countAvailableProblems(1L, 2L, 99L);
        verify(problemLoadPort).loadAvailableProblem(1L, 2L, 99L, 0);
        verify(chapterProgressPort).saveChapterProgress(progress);
    }

    @Test
    @DisplayName("랜덤 문제 조회는 더 이상 제공할 문제가 없으면 예외를 던진다")
    void shouldThrowWhenNoAvailableProblemExists() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        LoadProblemCorrectRatePort correctRatePort = mock(LoadProblemCorrectRatePort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ChapterProgressPort chapterProgressPort = mock(ChapterProgressPort.class);
        GetRandomProblemService service = new GetRandomProblemService(
                validationPort,
                correctRatePort,
                new ProblemPolicy(30),
                problemLoadPort,
                chapterProgressPort
        );

        ChapterProgress progress = new ChapterProgress(new UserId(2L), new ChapterId(1L));

        given(validationPort.existsUser(2L)).willReturn(true);
        given(validationPort.existsChapter(1L)).willReturn(true);
        given(chapterProgressPort.loadOrCreateChapterProgress(2L, 1L)).willReturn(progress);
        given(problemLoadPort.countAvailableProblems(1L, 2L, null)).willReturn(0L);

        assertThatThrownBy(() -> service.getRandomProblem(new GetRandomProblemCommand(1L, 2L)))
                .isInstanceOf(NoAvailableProblemException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NO_AVAILABLE_PROBLEM);
    }

    private MultipleChoiceProblem multipleChoiceProblem(Long problemId, Long chapterId, List<Integer> answers) {
        return new MultipleChoiceProblem(
                new ProblemId(problemId),
                new ChapterId(chapterId),
                "문제",
                "해설",
                List.of(
                        new Choice(1, "a"),
                        new Choice(2, "b"),
                        new Choice(3, "c"),
                        new Choice(4, "d"),
                        new Choice(5, "e")
                ),
                answers
        );
    }
}
