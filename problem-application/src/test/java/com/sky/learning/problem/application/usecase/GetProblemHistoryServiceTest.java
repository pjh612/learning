package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.ProblemPolicy;
import com.sky.learning.problem.application.dto.query.GetProblemHistoryQuery;
import com.sky.learning.problem.application.dto.query.ProblemCorrectRateSummary;
import com.sky.learning.problem.application.dto.result.MultipleChoiceAnswerContentResult;
import com.sky.learning.problem.application.dto.result.ProblemHistoryResult;
import com.sky.learning.problem.application.port.out.LoadProblemCorrectRatePort;
import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.ProblemAttempt;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.Choice;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceUserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemAttemptId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

class GetProblemHistoryServiceTest {

    @Test
    @DisplayName("풀이 이력 조회는 문제 정보와 사용자 답안, 정답률을 함께 반환한다")
    void shouldReturnProblemHistoryWithCorrectRate() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        LoadProblemCorrectRatePort correctRatePort = mock(LoadProblemCorrectRatePort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ProblemAttemptPort problemAttemptPort = mock(ProblemAttemptPort.class);
        GetProblemHistoryService service = new GetProblemHistoryService(
                validationPort,
                correctRatePort,
                new ProblemPolicy(30),
                problemLoadPort,
                problemAttemptPort
        );

        MultipleChoiceProblem problem = multipleChoiceProblem(10L, 1L, List.of(1, 2));
        ProblemAttempt attempt = ProblemAttempt.restore(
                new ProblemAttemptId(new UserId(2L), new ProblemId(10L)),
                new MultipleChoiceUserAnswer(List.of(1, 3)),
                AnswerStatus.PARTIAL,
                LocalDateTime.of(2026, 4, 5, 10, 0)
        );

        given(validationPort.existsUser(2L)).willReturn(true);
        given(problemLoadPort.loadProblem(10L)).willReturn(problem);
        given(problemAttemptPort.loadProblemAttempt(2L, 10L)).willReturn(Optional.of(attempt));
        given(correctRatePort.loadProblemCorrectRateSummary(10L)).willReturn(new ProblemCorrectRateSummary(10L, 30L, 20L));

        ProblemHistoryResult result = service.getProblemHistory(new GetProblemHistoryQuery(2L, 10L));

        assertThat(result.problemId()).isEqualTo(10L);
        assertThat(result.problemType()).isEqualTo(ProblemType.MULTIPLE_CHOICE);
        assertThat(result.answerStatus()).isEqualTo(AnswerStatus.PARTIAL);
        assertThat(((MultipleChoiceAnswerContentResult) result.problemAnswer()).answerNumbers()).containsExactly(1, 2);
        assertThat(((MultipleChoiceAnswerContentResult) result.userAnswer()).answerNumbers()).containsExactly(1, 3);
        assertThat(result.answerCorrectRate()).isEqualTo(67);
    }

    @Test
    @DisplayName("풀이 이력 조회는 제출 이력이 없으면 예외를 던진다")
    void shouldThrowWhenProblemHistoryDoesNotExist() {
        UserChapterValidationPort validationPort = mock(UserChapterValidationPort.class);
        LoadProblemCorrectRatePort correctRatePort = mock(LoadProblemCorrectRatePort.class);
        ProblemLoadPort problemLoadPort = mock(ProblemLoadPort.class);
        ProblemAttemptPort problemAttemptPort = mock(ProblemAttemptPort.class);
        GetProblemHistoryService service = new GetProblemHistoryService(
                validationPort,
                correctRatePort,
                new ProblemPolicy(30),
                problemLoadPort,
                problemAttemptPort
        );

        MultipleChoiceProblem problem = multipleChoiceProblem(10L, 1L, List.of(1, 2));

        given(validationPort.existsUser(2L)).willReturn(true);
        given(problemLoadPort.loadProblem(10L)).willReturn(problem);
        given(problemAttemptPort.loadProblemAttempt(2L, 10L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.getProblemHistory(new GetProblemHistoryQuery(2L, 10L)))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.PROBLEM_HISTORY_NOT_FOUND);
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
