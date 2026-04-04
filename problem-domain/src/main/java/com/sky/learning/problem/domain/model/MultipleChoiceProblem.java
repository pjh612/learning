package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.exception.InvalidAnswerException;
import com.sky.learning.problem.domain.model.vo.AnswerContent;
import com.sky.learning.problem.domain.model.vo.AnswerSubmission;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.Choice;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceAnswerContent;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceUserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserAnswer;

import java.util.List;
import java.util.Set;

public final class MultipleChoiceProblem extends Problem {

    private final List<Choice> choices;
    private final List<Integer> correctAnswerNumbers;

    public MultipleChoiceProblem(ProblemId id, ChapterId chapterId, String content, String explanation, List<Choice> choices,
                                 List<Integer> correctAnswerNumbers) {
        super(id, chapterId, content, explanation);
        this.choices = choices == null ? List.of() : List.copyOf(choices);
        this.correctAnswerNumbers = correctAnswerNumbers == null ? List.of() : correctAnswerNumbers.stream().distinct().sorted().toList();
        validate();
    }

    private void validate() {
        if (choices.size() != 5) {
            throw new DomainInvariantViolationException("객관식 문제는 선택지가 5개여야 합니다.");
        }
        if (correctAnswerNumbers.isEmpty()) {
            throw new DomainInvariantViolationException("객관식 문제의 정답은 비어 있을 수 없습니다.");
        }
        if (!validChoiceNumbers().containsAll(correctAnswerNumbers)) {
            throw new DomainInvariantViolationException("객관식 문제의 정답 번호는 선택지 범위 안에 있어야 합니다.");
        }
    }

    @Override
    public ProblemGrade grade(UserAnswer userAnswer) {
        return userAnswer.gradeBy(this);
    }

    public ProblemGrade grade(MultipleChoiceUserAnswer userAnswer) {
        List<Integer> submitted = userAnswer.selectedNumbers();
        AnswerStatus status;
        if (submitted.equals(correctAnswerNumbers)) {
            status = AnswerStatus.CORRECT;
        } else if (submitted.stream().anyMatch(correctAnswerNumbers::contains)) {
            status = AnswerStatus.PARTIAL;
        } else {
            status = AnswerStatus.WRONG;
        }

        return new ProblemGrade(id(), status, explanation(), correctAnswer());
    }

    @Override
    public UserAnswer createUserAnswer(AnswerSubmission submission) {
        if (!submission.multipleChoiceAnswers().isEmpty()) {
            if (submission.subjectiveAnswer() != null && !submission.subjectiveAnswer().isBlank()) {
                throw new InvalidAnswerException("객관식 문제에는 주관식 답안을 함께 보낼 수 없습니다.");
            }
            MultipleChoiceUserAnswer userAnswer = new MultipleChoiceUserAnswer(submission.multipleChoiceAnswers());
            if (!validChoiceNumbers().containsAll(userAnswer.selectedNumbers())) {
                throw new InvalidAnswerException("객관식 답안은 존재하는 선택지 번호만 선택할 수 있습니다.");
            }
            return userAnswer;
        }
        throw new InvalidAnswerException("객관식 답안은 최소 1개 이상 선택해야 합니다.");
    }

    @Override
    public ProblemType problemType() {
        return ProblemType.MULTIPLE_CHOICE;
    }

    public List<Choice> choices() {
        return choices;
    }

    @Override
    public AnswerContent correctAnswer() {
        return new MultipleChoiceAnswerContent(correctAnswerNumbers);
    }

    private Set<Integer> validChoiceNumbers() {
        return choices.stream()
                .map(Choice::number)
                .collect(java.util.stream.Collectors.toSet());
    }
}
