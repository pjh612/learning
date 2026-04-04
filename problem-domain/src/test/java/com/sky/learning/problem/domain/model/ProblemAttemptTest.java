package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.Choice;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceAnswerContent;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceUserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemAttemptId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemAttemptTest {

    @Test
    @DisplayName("제출 시 풀이 시도와 채점 결과 스냅샷을 함께 생성한다")
    void shouldCreateAttemptSnapshotWithGradedResultWhenSubmittingProblem() {
        Problem problem = new MultipleChoiceProblem(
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
                List.of(1, 2)
        );
        MultipleChoiceUserAnswer userAnswer = new MultipleChoiceUserAnswer(List.of(1, 3));
        LocalDateTime submittedAt = LocalDateTime.of(2026, 4, 4, 12, 0);

        ProblemAttempt.Submission submission = ProblemAttempt.submit(new UserId(100L), problem, userAnswer, submittedAt);

        assertThat(submission.attempt().id()).isEqualTo(new ProblemAttemptId(new UserId(100L), new ProblemId(1L)));
        assertThat(submission.attempt().userId()).isEqualTo(new UserId(100L));
        assertThat(submission.attempt().problemId()).isEqualTo(new ProblemId(1L));
        assertThat(submission.attempt().userAnswer()).isEqualTo(userAnswer);
        assertThat(submission.attempt().answerStatus()).isEqualTo(AnswerStatus.PARTIAL);
        assertThat(submission.attempt().submittedAt()).isEqualTo(submittedAt);
        assertThat(submission.grade().problemAnswer()).isEqualTo(new MultipleChoiceAnswerContent(List.of(1, 2)));
    }
}
