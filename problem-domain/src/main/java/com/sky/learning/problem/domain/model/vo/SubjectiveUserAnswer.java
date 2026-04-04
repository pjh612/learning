package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.exception.InvalidAnswerException;
import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.ProblemGrade;
import com.sky.learning.problem.domain.model.SubjectiveProblem;

public record SubjectiveUserAnswer(
        String value
) implements UserAnswer {

    @Override
    public ProblemGrade gradeBy(MultipleChoiceProblem problem) {
        throw new InvalidAnswerException("객관식 문제에는 객관식 답안이 필요합니다.");
    }

    @Override
    public ProblemGrade gradeBy(SubjectiveProblem problem) {
        return problem.grade(this);
    }

    @Override
    public AnswerContent content() {
        return new SubjectiveAnswerContent(value);
    }
}
