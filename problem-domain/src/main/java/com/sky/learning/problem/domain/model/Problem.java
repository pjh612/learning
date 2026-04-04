package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.model.vo.AnswerContent;
import com.sky.learning.problem.domain.model.vo.AnswerSubmission;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserAnswer;

public abstract sealed class Problem permits MultipleChoiceProblem, SubjectiveProblem {

    private final ProblemId id;
    private final ChapterId chapterId;
    private final String content;
    private final String explanation;

    protected Problem(ProblemId id, ChapterId chapterId, String content, String explanation) {
        if (id == null) {
            throw new DomainInvariantViolationException("problemId는 비어 있을 수 없습니다.");
        }
        if (chapterId == null) {
            throw new DomainInvariantViolationException("chapterId는 비어 있을 수 없습니다.");
        }
        if (content == null || content.isBlank()) {
            throw new DomainInvariantViolationException("problemContent는 비어 있을 수 없습니다.");
        }
        if (explanation == null || explanation.isBlank()) {
            throw new DomainInvariantViolationException("problemExplanation은 비어 있을 수 없습니다.");
        }
        this.id = id;
        this.chapterId = chapterId;
        this.content = content;
        this.explanation = explanation;
    }

    public abstract ProblemGrade grade(UserAnswer userAnswer);

    public abstract UserAnswer createUserAnswer(AnswerSubmission submission);

    public abstract ProblemType problemType();

    public abstract AnswerContent correctAnswer();

    public ProblemId id() {
        return id;
    }

    public ChapterId chapterId() {
        return chapterId;
    }

    public String content() {
        return content;
    }

    public String explanation() {
        return explanation;
    }
}
