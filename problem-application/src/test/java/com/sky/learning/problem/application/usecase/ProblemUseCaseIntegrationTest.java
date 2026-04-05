package com.sky.learning.problem.application.usecase;

import com.sky.learning.problem.application.dto.command.GetRandomProblemCommand;
import com.sky.learning.problem.application.dto.command.SkipProblemCommand;
import com.sky.learning.problem.application.dto.command.SubmitAnswerCommand;
import com.sky.learning.problem.application.dto.query.GetProblemHistoryQuery;
import com.sky.learning.problem.application.dto.result.ProblemHistoryResult;
import com.sky.learning.problem.application.dto.result.RandomMultipleChoiceProblemResult;
import com.sky.learning.problem.application.port.in.GetProblemHistoryUseCase;
import com.sky.learning.problem.application.port.in.GetRandomProblemUseCase;
import com.sky.learning.problem.application.port.in.SkipProblemUseCase;
import com.sky.learning.problem.application.port.in.SubmitAnswerUseCase;
import com.sky.learning.problem.ApplicationIntegrationTestConfiguration;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemChoiceEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = ApplicationIntegrationTestConfiguration.class)
@Transactional
class ProblemUseCaseIntegrationTest {

    @Autowired
    private GetRandomProblemUseCase getRandomProblemUseCase;

    @Autowired
    private SkipProblemUseCase skipProblemUseCase;

    @Autowired
    private SubmitAnswerUseCase submitAnswerUseCase;

    @Autowired
    private GetProblemHistoryUseCase getProblemHistoryUseCase;

    @Autowired
    private LearningUserJpaRepository learningUserRepository;

    @Autowired
    private ChapterJpaRepository chapterRepository;

    @Autowired
    private ProblemJpaRepository problemRepository;

    @Test
    @DisplayName("문제 스킵 이후 다음 조회에서만 제외되고 이후에는 다시 후보가 된다")
    void shouldExcludeSkippedProblemOnlyForNextSelection() {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity firstProblem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1));
        ProblemEntity secondProblem = saveMultipleChoiceProblem(chapter, "문제 2", List.of(2));

        skipProblemUseCase.skipProblem(new SkipProblemCommand(chapter.getId(), user.getId(), firstProblem.getId()));

        RandomMultipleChoiceProblemResult nextProblem = (RandomMultipleChoiceProblemResult) getRandomProblemUseCase.getRandomProblem(
                new GetRandomProblemCommand(chapter.getId(), user.getId())
        );
        assertThat(nextProblem.problemId()).isEqualTo(secondProblem.getId());

        submitAnswerUseCase.submitAnswer(new SubmitAnswerCommand(user.getId(), secondProblem.getId(), List.of(2), null));

        RandomMultipleChoiceProblemResult availableAgain = (RandomMultipleChoiceProblemResult) getRandomProblemUseCase.getRandomProblem(
                new GetRandomProblemCommand(chapter.getId(), user.getId())
        );
        assertThat(availableAgain.problemId()).isEqualTo(firstProblem.getId());
    }

    @Test
    @DisplayName("문제 제출 후 이력 조회는 정답률과 사용자 답안을 함께 반환한다")
    void shouldReturnSolvedHistoryWithRoundedCorrectRate() {
        LearningUserEntity user = learningUserRepository.save(new LearningUserEntity("user-1"));
        ChapterEntity chapter = chapterRepository.save(new ChapterEntity("chapter-1"));
        ProblemEntity problem = saveMultipleChoiceProblem(chapter, "문제 1", List.of(1, 2));
        problem.initializeStatistics(30L, 20L);

        submitAnswerUseCase.submitAnswer(new SubmitAnswerCommand(user.getId(), problem.getId(), List.of(1, 3), null));

        ProblemHistoryResult history = getProblemHistoryUseCase.getProblemHistory(new GetProblemHistoryQuery(user.getId(), problem.getId()));

        assertThat(history.problemType()).isEqualTo(ProblemType.MULTIPLE_CHOICE);
        assertThat(history.answerStatus()).isEqualTo(AnswerStatus.PARTIAL);
        assertThat(history.answerCorrectRate()).isEqualTo(65);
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
