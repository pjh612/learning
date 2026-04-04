package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.exception.InvalidAnswerException;
import com.sky.learning.problem.domain.model.vo.AnswerContent;
import com.sky.learning.problem.domain.model.vo.AnswerSubmission;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.SubjectiveAnswerContent;
import com.sky.learning.problem.domain.model.vo.SubjectiveUserAnswer;
import com.sky.learning.problem.domain.model.vo.UserAnswer;

public final class SubjectiveProblem extends Problem {

    private final String correctAnswer;

    public SubjectiveProblem(ProblemId id, ChapterId chapterId, String content, String explanation, String correctAnswer) {
        super(id, chapterId, content, explanation);
        if (correctAnswer == null || correctAnswer.isBlank()) {
            throw new DomainInvariantViolationException("주관식 문제의 정답은 비어 있을 수 없습니다.");
        }
        this.correctAnswer = correctAnswer;
    }

    @Override
    public ProblemGrade grade(UserAnswer userAnswer) {
        return userAnswer.gradeBy(this);
    }

    public ProblemGrade grade(SubjectiveUserAnswer subjectiveUserAnswer) {
        String submitted = subjectiveUserAnswer.value();
        AnswerStatus status = submitted != null && !submitted.isBlank() && correctAnswer.trim().equalsIgnoreCase(submitted.trim())
                ? AnswerStatus.CORRECT
                : AnswerStatus.WRONG;

        return new ProblemGrade(id(), status, explanation(), correctAnswer());
    }

    @Override
    public UserAnswer createUserAnswer(AnswerSubmission submission) {
        if (!submission.multipleChoiceAnswers().isEmpty()) {
            throw new InvalidAnswerException("주관식 문제에는 객관식 답안을 함께 보낼 수 없습니다.");
        }
        return new SubjectiveUserAnswer(submission.subjectiveAnswer());
    }

    @Override
    public ProblemType problemType() {
        return ProblemType.SUBJECTIVE;
    }

    @Override
    public AnswerContent correctAnswer() {
        return new SubjectiveAnswerContent(correctAnswer);
    }
}
