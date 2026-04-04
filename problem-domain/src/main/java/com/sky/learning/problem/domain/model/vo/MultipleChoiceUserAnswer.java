package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.exception.InvalidAnswerException;
import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.ProblemGrade;
import com.sky.learning.problem.domain.model.SubjectiveProblem;

import java.util.List;

public record MultipleChoiceUserAnswer(
        List<Integer> selectedNumbers
) implements UserAnswer {

    public MultipleChoiceUserAnswer {
        selectedNumbers = selectedNumbers == null ? List.of() : selectedNumbers.stream().distinct().sorted().toList();
    }

    @Override
    public ProblemGrade gradeBy(MultipleChoiceProblem problem) {
        return problem.grade(this);
    }

    @Override
    public ProblemGrade gradeBy(SubjectiveProblem problem) {
        throw new InvalidAnswerException("주관식 문제에는 주관식 답안이 필요합니다.");
    }

    @Override
    public AnswerContent content() {
        return new MultipleChoiceAnswerContent(selectedNumbers);
    }
}
