package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.exception.InvalidAnswerException;
import com.sky.learning.problem.domain.model.vo.AnswerSubmission;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceUserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.SubjectiveAnswerContent;
import com.sky.learning.problem.domain.model.vo.SubjectiveUserAnswer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubjectiveProblemTest {

    @Test
    @DisplayName("주관식 문제는 대소문자와 공백을 무시하고 정답 여부를 판정한다")
    void shouldGradeSubjectiveAnswerIgnoringCaseAndWhitespace() {
        SubjectiveProblem problem = subjectiveProblem("JPA");

        ProblemGrade correctGrade = problem.grade(new SubjectiveUserAnswer("  jpa  "));
        ProblemGrade wrongGrade = problem.grade(new SubjectiveUserAnswer("hibernate"));

        assertThat(correctGrade.answerStatus()).isEqualTo(AnswerStatus.CORRECT);
        assertThat(wrongGrade.answerStatus()).isEqualTo(AnswerStatus.WRONG);
        assertThat(correctGrade.problemAnswer()).isEqualTo(new SubjectiveAnswerContent("JPA"));
    }

    @Test
    @DisplayName("주관식 문제는 객관식 답안을 받으면 예외를 던지고 서술형 답안을 생성한다")
    void shouldCreateSubjectiveAnswerAndRejectMultipleChoiceSubmission() {
        SubjectiveProblem problem = subjectiveProblem("정답");

        SubjectiveUserAnswer userAnswer = (SubjectiveUserAnswer) problem.createUserAnswer(
                new AnswerSubmission(null, "사용자 답안")
        );

        assertThat(userAnswer.value()).isEqualTo("사용자 답안");

        assertThatThrownBy(() -> problem.createUserAnswer(new AnswerSubmission(java.util.List.of(1), null)))
                .isInstanceOf(InvalidAnswerException.class)
                .hasMessage("주관식 문제에는 객관식 답안을 함께 보낼 수 없습니다.");
    }

    @Test
    @DisplayName("주관식 문제는 정답이 비어 있으면 생성할 수 없다")
    void shouldThrowWhenSubjectiveCorrectAnswerIsBlank() {
        assertThatThrownBy(() -> subjectiveProblem(" "))
                .isInstanceOf(DomainInvariantViolationException.class)
                .hasMessage("주관식 문제의 정답은 비어 있을 수 없습니다.");
    }

    @Test
    @DisplayName("주관식 문제는 객관식 답안 타입으로 채점할 수 없다")
    void shouldThrowWhenGradingSubjectiveProblemWithMultipleChoiceAnswer() {
        SubjectiveProblem problem = subjectiveProblem("정답");

        assertThatThrownBy(() -> problem.grade(new MultipleChoiceUserAnswer(java.util.List.of(1))))
                .isInstanceOf(InvalidAnswerException.class)
                .hasMessage("주관식 문제에는 주관식 답안이 필요합니다.");
    }

    private SubjectiveProblem subjectiveProblem(String correctAnswer) {
        return new SubjectiveProblem(
                new ProblemId(1L),
                new ChapterId(10L),
                "문제",
                "해설",
                correctAnswer
        );
    }
}
