package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Table(
        name = "problem_attempts",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_problem_attempt_user_problem", columnNames = {"user_id", "problem_id"})
        }
)
public class ProblemAttemptEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private LearningUserEntity user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private ProblemEntity problem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnswerStatus answerStatus;

    @Convert(converter = IntegerListConverter.class)
    @Column(name = "multiple_choice_user_answers", length = 100)
    private List<Integer> multipleChoiceUserAnswers = List.of();

    @Column(length = 500)
    private String subjectiveUserAnswer;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    protected ProblemAttemptEntity() {
    }

    public ProblemAttemptEntity(LearningUserEntity user, ProblemEntity problem, AnswerStatus answerStatus, List<Integer> multipleChoiceUserAnswers,
                                String subjectiveUserAnswer, LocalDateTime submittedAt) {
        this.user = user;
        this.problem = problem;
        this.answerStatus = answerStatus;
        this.multipleChoiceUserAnswers = multipleChoiceUserAnswers == null
                ? List.of()
                : multipleChoiceUserAnswers.stream().distinct().sorted().toList();
        this.subjectiveUserAnswer = subjectiveUserAnswer;
        this.submittedAt = submittedAt;
    }

    public Long getUserId() {
        return user.getId();
    }

    public Long getProblemId() {
        return problem.getId();
    }

}
