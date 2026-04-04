package com.sky.learning.problem.domain.model.vo;

import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.ProblemGrade;
import com.sky.learning.problem.domain.model.SubjectiveProblem;

public sealed interface UserAnswer permits MultipleChoiceUserAnswer, SubjectiveUserAnswer {

    ProblemGrade gradeBy(MultipleChoiceProblem problem);

    ProblemGrade gradeBy(SubjectiveProblem problem);

    AnswerContent content();
}
