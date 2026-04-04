package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.dto.command.SkipProblemCommand;
import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.common.exception.ConflictException;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SkipProblemServiceTest {

    @Test
    @DisplayName("문제 스킵은 진행 상태에 직전 스킵 문제를 기록한다")
    void shouldStoreLastSkippedProblemWhenSkippingProblem() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ProblemAttemptPort problemAttemptPort = mock(ProblemAttemptPort.class);
        ChapterProgressPort chapterProgressPort = mock(ChapterProgressPort.class);
        SkipProblemService service = new SkipProblemService(
                validationPort,
                problemLoadPort,
                problemAttemptPort,
                chapterProgressPort
        );

        ChapterProgress progress = new ChapterProgress(new UserId(2L), new ChapterId(1L));

        given(validationPort.existsUser(2L)).willReturn(true);
        given(validationPort.existsChapter(1L)).willReturn(true);
        given(problemLoadPort.existsProblemInChapter(1L, 10L)).willReturn(true);
        given(problemAttemptPort.existsProblemAttempt(2L, 10L)).willReturn(false);
        given(chapterProgressPort.loadOrCreateChapterProgress(2L, 1L)).willReturn(progress);

        service.skipProblem(new SkipProblemCommand(1L, 2L, 10L));

        assertThat(progress.lastSkippedProblemId()).isNotNull();
        assertThat(progress.lastSkippedProblemId().value()).isEqualTo(10L);
        verify(chapterProgressPort).saveChapterProgress(progress);
    }

    @Test
    @DisplayName("문제 스킵은 단원에 속하지 않은 문제를 건너뛰려 하면 예외를 던진다")
    void shouldThrowWhenProblemDoesNotBelongToChapter() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ProblemAttemptPort problemAttemptPort = mock(ProblemAttemptPort.class);
        ChapterProgressPort chapterProgressPort = mock(ChapterProgressPort.class);
        SkipProblemService service = new SkipProblemService(
                validationPort,
                problemLoadPort,
                problemAttemptPort,
                chapterProgressPort
        );

        given(validationPort.existsUser(2L)).willReturn(true);
        given(validationPort.existsChapter(1L)).willReturn(true);
        given(problemLoadPort.existsProblemInChapter(1L, 10L)).willReturn(false);

        assertThatThrownBy(() -> service.skipProblem(new SkipProblemCommand(1L, 2L, 10L)))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROBLEM_NOT_FOUND);
    }

    @Test
    @DisplayName("문제 스킵은 이미 제출한 문제에 대해 요청되면 예외를 던진다")
    void shouldThrowWhenSkippingAlreadySubmittedProblem() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ProblemAttemptPort problemAttemptPort = mock(ProblemAttemptPort.class);
        ChapterProgressPort chapterProgressPort = mock(ChapterProgressPort.class);
        SkipProblemService service = new SkipProblemService(
                validationPort,
                problemLoadPort,
                problemAttemptPort,
                chapterProgressPort
        );

        given(validationPort.existsUser(2L)).willReturn(true);
        given(validationPort.existsChapter(1L)).willReturn(true);
        given(problemLoadPort.existsProblemInChapter(1L, 10L)).willReturn(true);
        given(problemAttemptPort.existsProblemAttempt(2L, 10L)).willReturn(true);

        assertThatThrownBy(() -> service.skipProblem(new SkipProblemCommand(1L, 2L, 10L)))
                .isInstanceOf(ConflictException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROBLEM_ALREADY_SUBMITTED);
    }
}
