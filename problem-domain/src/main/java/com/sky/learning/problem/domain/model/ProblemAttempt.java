package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.model.vo.UserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemAttemptId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;

import java.time.LocalDateTime;

public final class ProblemAttempt {

    private final ProblemAttemptId id;
    private final UserAnswer userAnswer;
    private final AnswerStatus answerStatus;
    private final LocalDateTime submittedAt;

    private ProblemAttempt(ProblemAttemptId id, UserAnswer userAnswer, AnswerStatus answerStatus,
                           LocalDateTime submittedAt) {
        if (id == null) {
            throw new DomainInvariantViolationException("attemptId는 비어 있을 수 없습니다.");
        }
        if (userAnswer == null) {
            throw new DomainInvariantViolationException("userAnswer는 비어 있을 수 없습니다.");
        }
        if (answerStatus == null) {
            throw new DomainInvariantViolationException("answerStatus는 비어 있을 수 없습니다.");
        }
        if (submittedAt == null) {
            throw new DomainInvariantViolationException("submittedAt은 비어 있을 수 없습니다.");
        }
        this.id = id;
        this.userAnswer = userAnswer;
        this.answerStatus = answerStatus;
        this.submittedAt = submittedAt;
    }

    public static Submission submit(UserId userId, Problem problem, UserAnswer userAnswer, LocalDateTime submittedAt) {
        ProblemGrade grade = problem.grade(userAnswer);
        ProblemAttempt problemAttempt = new ProblemAttempt(
                new ProblemAttemptId(userId, problem.id()),
                userAnswer,
                grade.answerStatus(),
                submittedAt
        );
        return new Submission(problemAttempt, grade);
    }

    public static ProblemAttempt restore(ProblemAttemptId id, UserAnswer userAnswer, AnswerStatus answerStatus,
                                         LocalDateTime submittedAt) {
        return new ProblemAttempt(id, userAnswer, answerStatus, submittedAt);
    }

    public ProblemAttemptId id() {
        return id;
    }

    public UserId userId() {
        return id.userId();
    }

    public ProblemId problemId() {
        return id.problemId();
    }

    public UserAnswer userAnswer() {
        return userAnswer;
    }

    public AnswerStatus answerStatus() {
        return answerStatus;
    }

    public LocalDateTime submittedAt() {
        return submittedAt;
    }

    public record Submission(
            ProblemAttempt attempt,
            ProblemGrade grade
    ) {
        public Submission {
            if (attempt == null) {
                throw new DomainInvariantViolationException("attempt는 비어 있을 수 없습니다.");
            }
            if (grade == null) {
                throw new DomainInvariantViolationException("grade는 비어 있을 수 없습니다.");
            }
        }
    }
}
