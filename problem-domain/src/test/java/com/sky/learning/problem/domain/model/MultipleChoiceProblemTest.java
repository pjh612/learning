package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.exception.InvalidAnswerException;
import com.sky.learning.problem.domain.model.vo.AnswerSubmission;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.Choice;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceAnswerContent;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceUserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.SubjectiveUserAnswer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MultipleChoiceProblemTest {

    @Test
    @DisplayName("객관식 문제는 정답 일치 여부에 따라 정답, 부분 정답, 오답을 판정한다")
    void shouldGradeCorrectPartialAndWrongForMultipleChoiceProblem() {
        MultipleChoiceProblem problem = multipleChoiceProblem(List.of(1, 2));

        ProblemGrade correctGrade = problem.grade(new MultipleChoiceUserAnswer(List.of(2, 1)));
        ProblemGrade partialGrade = problem.grade(new MultipleChoiceUserAnswer(List.of(1, 3)));
        ProblemGrade wrongGrade = problem.grade(new MultipleChoiceUserAnswer(List.of(4, 5)));

        assertThat(correctGrade.answerStatus()).isEqualTo(AnswerStatus.CORRECT);
        assertThat(partialGrade.answerStatus()).isEqualTo(AnswerStatus.PARTIAL);
        assertThat(wrongGrade.answerStatus()).isEqualTo(AnswerStatus.WRONG);
        assertThat(correctGrade.problemAnswer()).isEqualTo(new MultipleChoiceAnswerContent(List.of(1, 2)));
    }

    @Test
    @DisplayName("객관식 답안 생성 시 답안 번호를 정렬 중복 제거하고 사용자 답안으로 만든다")
    void shouldNormalizeMultipleChoiceAnswerWhenCreatingUserAnswer() {
        MultipleChoiceProblem problem = multipleChoiceProblem(List.of(1, 2));

        MultipleChoiceUserAnswer userAnswer = (MultipleChoiceUserAnswer) problem.createUserAnswer(
                new AnswerSubmission(List.of(2, 1, 2), null)
        );

        assertThat(userAnswer.selectedNumbers()).containsExactly(1, 2);
    }

    @Test
    @DisplayName("객관식 문제는 존재하지 않는 보기 번호나 주관식 답안을 받으면 예외를 던진다")
    void shouldThrowWhenMultipleChoiceSubmissionContainsInvalidInput() {
        MultipleChoiceProblem problem = multipleChoiceProblem(List.of(1, 2));

        assertThatThrownBy(() -> problem.createUserAnswer(new AnswerSubmission(List.of(66), null)))
                .isInstanceOf(InvalidAnswerException.class)
                .hasMessage("객관식 답안은 존재하는 선택지 번호만 선택할 수 있습니다.");

        assertThatThrownBy(() -> problem.createUserAnswer(new AnswerSubmission(List.of(1), "서술형 답안")))
                .isInstanceOf(InvalidAnswerException.class)
                .hasMessage("객관식 문제에는 주관식 답안을 함께 보낼 수 없습니다.");

        assertThatThrownBy(() -> problem.createUserAnswer(new AnswerSubmission(List.of(), null)))
                .isInstanceOf(InvalidAnswerException.class)
                .hasMessage("객관식 답안은 최소 1개 이상 선택해야 합니다.");
    }

    @Test
    @DisplayName("객관식 문제는 선택지가 5개가 아니거나 정답 번호가 범위를 벗어나면 생성할 수 없다")
    void shouldThrowWhenMultipleChoiceProblemInvariantIsBroken() {
        assertThatThrownBy(() -> new MultipleChoiceProblem(
                new ProblemId(1L),
                new ChapterId(10L),
                "문제",
                "해설",
                List.of(
                        new Choice(1, "a"),
                        new Choice(2, "b"),
                        new Choice(3, "c"),
                        new Choice(4, "d")
                ),
                List.of(1)
        )).isInstanceOf(DomainInvariantViolationException.class)
                .hasMessage("객관식 문제는 선택지가 5개여야 합니다.");

        assertThatThrownBy(() -> multipleChoiceProblem(List.of(6)))
                .isInstanceOf(DomainInvariantViolationException.class)
                .hasMessage("객관식 문제의 정답 번호는 선택지 범위 안에 있어야 합니다.");
    }

    @Test
    @DisplayName("객관식 문제는 주관식 답안 타입으로 채점할 수 없다")
    void shouldThrowWhenGradingMultipleChoiceProblemWithSubjectiveAnswer() {
        MultipleChoiceProblem problem = multipleChoiceProblem(List.of(1, 2));

        assertThatThrownBy(() -> problem.grade(new SubjectiveUserAnswer("서술형 답안")))
                .isInstanceOf(InvalidAnswerException.class)
                .hasMessage("객관식 문제에는 객관식 답안이 필요합니다.");
    }

    private MultipleChoiceProblem multipleChoiceProblem(List<Integer> correctAnswers) {
        return new MultipleChoiceProblem(
                new ProblemId(1L),
                new ChapterId(10L),
                "문제",
                "해설",
                List.of(
                        new Choice(1, "a"),
                        new Choice(2, "b"),
                        new Choice(3, "c"),
                        new Choice(4, "d"),
                        new Choice(5, "e")
                ),
                correctAnswers
        );
    }
}
