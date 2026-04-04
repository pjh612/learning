package com.sky.learning.problem.infrastructure.persistence.jpa.mapper;

import com.sky.learning.problem.application.dto.query.ProblemCorrectRateSummary;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.domain.model.MultipleChoiceProblem;
import com.sky.learning.problem.domain.model.ProblemAttempt;
import com.sky.learning.problem.domain.model.Problem;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.domain.model.SubjectiveProblem;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.Choice;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceUserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemAttemptId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.SubjectiveUserAnswer;
import com.sky.learning.problem.domain.model.vo.UserAnswer;
import com.sky.learning.problem.domain.model.vo.UserId;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemAttemptEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemChoiceEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemStatisticsEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.UserChapterProgressEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProblemPersistenceMapper {

    public Problem toDomainProblem(ProblemEntity entity) {
        List<Choice> choices = entity.getChoices().stream().map(this::toDomainChoice).toList();
        if (entity.getType() == ProblemType.MULTIPLE_CHOICE) {
            return new MultipleChoiceProblem(
                    new ProblemId(entity.getId()),
                    new ChapterId(entity.getChapter().getId()),
                    entity.getContent(),
                    entity.getExplanation(),
                    choices,
                    entity.getMultipleChoiceAnswerNumbers()
            );
        }
        return new SubjectiveProblem(
                new ProblemId(entity.getId()),
                new ChapterId(entity.getChapter().getId()),
                entity.getContent(),
                entity.getExplanation(),
                entity.getSubjectiveAnswerText()
        );
    }

    public ProblemAttempt toDomainProblemAttempt(ProblemAttemptEntity entity) {
        UserAnswer userAnswer = entity.getProblem().getType() == ProblemType.MULTIPLE_CHOICE
                ? new MultipleChoiceUserAnswer(entity.getMultipleChoiceUserAnswers())
                : new SubjectiveUserAnswer(entity.getSubjectiveUserAnswer());
        return ProblemAttempt.restore(
                new ProblemAttemptId(new UserId(entity.getUserId()), new ProblemId(entity.getProblemId())),
                userAnswer,
                entity.getAnswerStatus(),
                entity.getSubmittedAt()
        );
    }

    public ChapterProgress toDomainChapterProgress(UserChapterProgressEntity entity) {
        return new ChapterProgress(
                new UserId(entity.getUserId()),
                new ChapterId(entity.getChapterId()),
                entity.getLastSkippedProblemId() == null ? null : new ProblemId(entity.getLastSkippedProblemId())
        );
    }

    public void applyChapterProgress(UserChapterProgressEntity entity, ChapterProgress chapterProgress) {
        if (chapterProgress.lastSkippedProblemId() == null) {
            entity.clearLastSkippedProblemId();
            return;
        }
        entity.updateLastSkippedProblemId(chapterProgress.lastSkippedProblemId().value());
    }

    public ProblemAttemptEntity toProblemAttemptEntity(ProblemAttempt problemAttempt, LearningUserEntity user, ProblemEntity problem) {
        return new ProblemAttemptEntity(
                user,
                problem,
                problemAttempt.answerStatus(),
                extractMultipleChoiceAnswers(problemAttempt.userAnswer()),
                extractSubjectiveAnswer(problemAttempt.userAnswer()),
                problemAttempt.submittedAt()
        );
    }

    public ProblemCorrectRateSummary toProblemCorrectRateSummary(ProblemStatisticsEntity entity) {
        return new ProblemCorrectRateSummary(entity.getProblemId(), entity.getSubmittedUserCount(), entity.getCorrectUserCount());
    }

    private Choice toDomainChoice(ProblemChoiceEntity entity) {
        return new Choice(entity.getChoiceNumber(), entity.getContent());
    }

    private List<Integer> extractMultipleChoiceAnswers(UserAnswer userAnswer) {
        if (userAnswer instanceof MultipleChoiceUserAnswer multipleChoiceUserAnswer) {
            return multipleChoiceUserAnswer.selectedNumbers();
        }
        return null;
    }

    private String extractSubjectiveAnswer(UserAnswer userAnswer) {
        if (userAnswer instanceof SubjectiveUserAnswer subjectiveUserAnswer) {
            return subjectiveUserAnswer.value();
        }
        return null;
    }
}
