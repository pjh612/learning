package com.sky.learning.problem.infrastructure.persistence.jpa;

import com.sky.learning.problem.application.dto.query.ProblemCorrectRateSummary;
import com.sky.learning.problem.common.exception.ConflictException;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.Problem;
import com.sky.learning.problem.domain.model.ProblemAttempt;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.domain.model.vo.AnswerSubmission;
import com.sky.learning.problem.domain.model.vo.MultipleChoiceUserAnswer;
import com.sky.learning.problem.domain.model.vo.ProblemAttemptId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;
import com.sky.learning.problem.infrastructure.persistence.jpa.adapter.ProblemAttemptPersistenceAdapter;
import com.sky.learning.problem.infrastructure.persistence.jpa.adapter.ProblemLoadPersistenceAdapter;
import com.sky.learning.problem.infrastructure.persistence.jpa.adapter.ProblemStatisticsPersistenceAdapter;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemChoiceEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import com.sky.learning.problem.InfrastructureIntegrationTestConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = InfrastructureIntegrationTestConfiguration.class)
@Transactional
class ProblemPersistenceIntegrationTest {

    @Autowired
    private ProblemLoadPersistenceAdapter problemLoadPersistenceAdapter;

    @Autowired
    private ProblemAttemptPersistenceAdapter problemAttemptPersistenceAdapter;

    @Autowired
    private ProblemStatisticsPersistenceAdapter problemStatisticsPersistenceAdapter;

    @Autowired
    private LearningUserJpaRepository learningUserRepository;

    @Autowired
    private ChapterJpaRepository chapterRepository;

    @Autowired
    private ProblemJpaRepository problemRepository;

    @Test
    @DisplayName("랜덤 문제 조회용 영속성 로직은 이미 푼 문제와 직전 스킵 문제를 제외한다")
    void shouldExcludeSolvedAndSkippedProblemsWhenLoadingAvailableProblem() {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity skippedProblem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));
        ProblemEntity solvedProblem = saveMultipleChoiceProblem(chapter, "문제 2", List.of(2));
        ProblemEntity remainingProblem = saveMultipleChoiceProblem(chapter, "문제 3", List.of(3));

        problemAttemptPersistenceAdapter.saveProblemAttempt(ProblemAttempt.restore(
                new ProblemAttemptId(new UserId(user.getId()), new ProblemId(solvedProblem.getId())),
                new MultipleChoiceUserAnswer(List.of(2)),
                AnswerStatus.CORRECT,
                LocalDateTime.now()
        ));

        long count = problemLoadPersistenceAdapter.countAvailableProblems(chapter.getId(), user.getId(), skippedProblem.getId());
        Problem loaded = problemLoadPersistenceAdapter.loadAvailableProblem(chapter.getId(), user.getId(), skippedProblem.getId(), 0)
                .orElseThrow();

        assertThat(count).isEqualTo(1L);
        assertThat(loaded.id().value()).isEqualTo(remainingProblem.getId());
    }

    @Test
    @DisplayName("풀이 이력 저장은 사용자-문제 유니크 제약을 지켜 중복 저장을 막는다")
    void shouldTranslateDuplicateAttemptConstraintToConflict() {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));

        ProblemAttempt attempt = ProblemAttempt.submit(
                new UserId(user.getId()),
                problemLoadPersistenceAdapter.loadProblem(problem.getId()),
                problemLoadPersistenceAdapter.loadProblem(problem.getId()).createUserAnswer(new AnswerSubmission(List.of(1), null)),
                LocalDateTime.now()
        ).attempt();

        problemAttemptPersistenceAdapter.saveProblemAttempt(attempt);

        assertThatThrownBy(() -> problemAttemptPersistenceAdapter.saveProblemAttempt(attempt))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("정답률 통계 저장은 제출 수와 정답 수를 원자적으로 증가시킨다")
    void shouldIncrementProblemStatisticsCounts() {
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));

        problemStatisticsPersistenceAdapter.recordSubmissionStatistics(problem.getId(), AnswerStatus.PARTIAL);
        problemStatisticsPersistenceAdapter.recordSubmissionStatistics(problem.getId(), AnswerStatus.CORRECT);

        ProblemCorrectRateSummary summary = problemStatisticsPersistenceAdapter.loadProblemCorrectRateSummary(problem.getId());

        assertThat(summary.solverCount()).isEqualTo(2L);
        assertThat(summary.correctCount()).isEqualTo(1L);
    }

    private ProblemEntity saveMultipleChoiceProblem(ChapterEntity chapter, String content, List<Integer> answers) {
        return problemRepository.save(new ProblemEntity(
                chapter,
                ProblemType.MULTIPLE_CHOICE,
                content,
                content + " 해설",
                answers,
                null,
                List.of(
                        new ProblemChoiceEntity(1, "선지 1"),
                        new ProblemChoiceEntity(2, "선지 2"),
                        new ProblemChoiceEntity(3, "선지 3"),
                        new ProblemChoiceEntity(4, "선지 4"),
                        new ProblemChoiceEntity(5, "선지 5")
                )
        ));
    }
}
