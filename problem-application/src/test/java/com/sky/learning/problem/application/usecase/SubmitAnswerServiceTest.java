package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.dto.command.SubmitAnswerCommand;
import com.sky.learning.problem.application.dto.result.MultipleChoiceAnswerContentResult;
import com.sky.learning.problem.application.dto.result.SubmitAnswerResult;
import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.RecordProblemStatisticsPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.ProblemAttempt;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.common.exception.ConflictException;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.Choice;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class SubmitAnswerServiceTest {

    @Test
    @DisplayName("문제 제출은 풀이 이력과 통계를 저장하고 진행 상태를 초기화한다")
    void shouldSaveAttemptRecordStatisticsAndClearProgressWhenSubmittingAnswer() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ProblemAttemptPort problemAttemptPort = mock(ProblemAttemptPort.class);
        ChapterProgressPort chapterProgressPort = mock(ChapterProgressPort.class);
        RecordProblemStatisticsPort statisticsPort = mock(RecordProblemStatisticsPort.class);
        SubmitAnswerService service = new SubmitAnswerService(
                validationPort,
                problemLoadPort,
                problemAttemptPort,
                chapterProgressPort,
                statisticsPort
        );

        MultipleChoiceProblem problem = multipleChoiceProblem(10L, 1L, List.of(1, 2));
        ChapterProgress progress = new ChapterProgress(new UserId(2L), new ChapterId(1L), new ProblemId(99L));

        given(validationPort.existsUser(2L)).willReturn(true);
        given(problemLoadPort.loadProblem(10L)).willReturn(problem);
        given(problemAttemptPort.existsProblemAttempt(2L, 10L)).willReturn(false);
        given(chapterProgressPort.loadOrCreateChapterProgress(2L, 1L)).willReturn(progress);

        SubmitAnswerResult result = service.submitAnswer(new SubmitAnswerCommand(2L, 10L, List.of(1, 3), null));

        assertThat(result.problemId()).isEqualTo(10L);
        assertThat(result.problemType()).isEqualTo(ProblemType.MULTIPLE_CHOICE);
        assertThat(result.answerStatus()).isEqualTo(AnswerStatus.PARTIAL);
        assertThat(((MultipleChoiceAnswerContentResult) result.problemAnswer()).answerNumbers()).containsExactly(1, 2);
        assertThat(progress.lastSkippedProblemId()).isNull();

        ArgumentCaptor<ProblemAttempt> attemptCaptor = ArgumentCaptor.forClass(ProblemAttempt.class);
        verify(problemAttemptPort).saveProblemAttempt(attemptCaptor.capture());
        assertThat(attemptCaptor.getValue().problemId().value()).isEqualTo(10L);
        assertThat(attemptCaptor.getValue().userId().value()).isEqualTo(2L);
        assertThat(attemptCaptor.getValue().answerStatus()).isEqualTo(AnswerStatus.PARTIAL);

        verify(statisticsPort).recordSubmissionStatistics(10L, AnswerStatus.PARTIAL);
        verify(chapterProgressPort).saveChapterProgress(progress);
    }

    @Test
    @DisplayName("문제 제출은 이미 푼 문제에 대해 다시 요청되면 예외를 던진다")
    void shouldThrowWhenSubmittingAlreadySolvedProblem() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ProblemAttemptPort problemAttemptPort = mock(ProblemAttemptPort.class);
        ChapterProgressPort chapterProgressPort = mock(ChapterProgressPort.class);
        RecordProblemStatisticsPort statisticsPort = mock(RecordProblemStatisticsPort.class);
        SubmitAnswerService service = new SubmitAnswerService(
                validationPort,
                problemLoadPort,
                problemAttemptPort,
                chapterProgressPort,
                statisticsPort
        );

        MultipleChoiceProblem problem = multipleChoiceProblem(10L, 1L, List.of(1, 2));

        given(validationPort.existsUser(2L)).willReturn(true);
        given(problemLoadPort.loadProblem(10L)).willReturn(problem);
        given(problemAttemptPort.existsProblemAttempt(2L, 10L)).willReturn(true);

        assertThatThrownBy(() -> service.submitAnswer(new SubmitAnswerCommand(2L, 10L, List.of(1, 3), null)))
                .isInstanceOf(ConflictException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROBLEM_ALREADY_SUBMITTED);

        verify(problemAttemptPort, never()).saveProblemAttempt(org.mockito.ArgumentMatchers.any());
        verify(statisticsPort, never()).recordSubmissionStatistics(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any());
        verify(chapterProgressPort, never()).saveChapterProgress(org.mockito.ArgumentMatchers.any());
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
