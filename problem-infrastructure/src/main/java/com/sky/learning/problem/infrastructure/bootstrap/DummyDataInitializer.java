package com.sky.learning.problem.infrastructure.bootstrap;

import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemAttemptEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemAttemptJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemChoiceEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemStatisticsJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Transactional
@ConditionalOnProperty(prefix = "app.dummy-data", name = "enabled", havingValue = "true")
public class DummyDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DummyDataInitializer.class);

    private final LearningUserJpaRepository learningUserRepository;
    private final ChapterJpaRepository chapterRepository;
    private final ProblemJpaRepository problemRepository;
    private final ProblemAttemptJpaRepository problemAttemptRepository;
    private final ProblemStatisticsJpaRepository problemStatisticsRepository;

    public DummyDataInitializer(LearningUserJpaRepository learningUserRepository,
                                ChapterJpaRepository chapterRepository,
                                ProblemJpaRepository problemRepository,
                                ProblemAttemptJpaRepository problemAttemptRepository,
                                ProblemStatisticsJpaRepository problemStatisticsRepository) {
        this.learningUserRepository = learningUserRepository;
        this.chapterRepository = chapterRepository;
        this.problemRepository = problemRepository;
        this.problemAttemptRepository = problemAttemptRepository;
        this.problemStatisticsRepository = problemStatisticsRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (hasExistingData()) {
            log.info("Dummy data initialization skipped because data already exists.");
            return;
        }

        List<LearningUserEntity> users = seedUsers();
        ChapterEntity javaBasics = chapterRepository.save(new ChapterEntity("Java Basics"));
        ChapterEntity springJpa = chapterRepository.save(new ChapterEntity("Spring & JPA"));

        ProblemEntity javaProblem1 = saveMultipleChoiceProblem(
                javaBasics,
                "JDK에 포함되지 않는 것을 고르세요.",
                "Spring Boot는 JDK 도구가 아니라 별도 프레임워크입니다.",
                List.of(5),
                "javac", "java", "javadoc", "jar", "Spring Boot"
        );
        ProblemEntity javaProblem2 = saveMultipleChoiceProblem(
                javaBasics,
                "Java 컬렉션 프레임워크의 인터페이스를 모두 고르세요.",
                "List와 Set은 인터페이스이고 HashMap은 구현체입니다.",
                List.of(1, 3),
                "List", "HashMap", "Set", "StringBuilder", "LocalDate"
        );
        ProblemEntity javaProblem3 = saveSubjectiveProblem(
                javaBasics,
                "Java Persistence API의 약자를 입력하세요.",
                "정답은 JPA입니다.",
                "JPA"
        );
        ProblemEntity springProblem1 = saveMultipleChoiceProblem(
                springJpa,
                "JPA 1차 캐시에 대한 설명으로 옳은 것을 고르세요.",
                "영속성 컨텍스트는 같은 트랜잭션 안에서 동일 식별자의 엔티티를 1차 캐시에 보관합니다.",
                List.of(2),
                "DB 조회 결과만 캐시한다",
                "영속성 컨텍스트가 관리하는 엔티티를 보관한다",
                "애플리케이션 전체에서 공유된다",
                "트랜잭션이 끝나도 항상 유지된다",
                "2차 캐시와 동일하다"
        );
        ProblemEntity springProblem2 = saveSubjectiveProblem(
                springJpa,
                "스프링 빈 초기화 콜백 어노테이션 이름을 입력하세요. @ 는 제외합니다.",
                "정답은 PostConstruct입니다.",
                "PostConstruct"
        );
        ProblemEntity springProblem3 = saveMultipleChoiceProblem(
                springJpa,
                "스프링의 기본 트랜잭션 전파 속성을 고르세요.",
                "기본값은 REQUIRED입니다.",
                List.of(1),
                "REQUIRED", "MANDATORY", "NEVER", "SUPPORTS", "NOT_SUPPORTED"
        );

        seedMultipleChoiceAttempts(
                javaProblem1,
                users.subList(3, 33),
                21,
                4,
                List.of(5),
                List.of(4, 5),
                List.of(4),
                LocalDateTime.now().minusDays(5)
        );
        seedMultipleChoiceAttempts(
                javaProblem2,
                users.subList(3, 15),
                6,
                3,
                List.of(1, 3),
                List.of(1, 2),
                List.of(2),
                LocalDateTime.now().minusDays(3)
        );
        seedSubjectiveAttempt(
                springProblem2,
                users.getFirst(),
                AnswerStatus.CORRECT,
                "PostConstruct",
                LocalDateTime.now().minusDays(1)
        );

        log.info("Dummy data initialized. users={}, chapters={}, problems={}, attempts={}, statistics={}",
                learningUserRepository.count(),
                chapterRepository.count(),
                problemRepository.count(),
                problemAttemptRepository.count(),
                problemStatisticsRepository.count());
        log.info("Demo user ids: [{} {}, {}], chapter ids: [{} {}], sample problem ids: [{} {} {}]",
                users.get(0).getId(),
                users.get(1).getId(),
                users.get(2).getId(),
                javaBasics.getId(),
                springJpa.getId(),
                javaProblem1.getId(),
                javaProblem2.getId(),
                springProblem2.getId());
    }

    private boolean hasExistingData() {
        return learningUserRepository.count() > 0
                || chapterRepository.count() > 0
                || problemRepository.count() > 0;
    }

    private List<LearningUserEntity> seedUsers() {
        List<LearningUserEntity> users = new ArrayList<>();
        users.add(new LearningUserEntity("demo-user-1"));
        users.add(new LearningUserEntity("demo-user-2"));
        users.add(new LearningUserEntity("demo-user-3"));
        for (int number = 4; number <= 35; number++) {
            users.add(new LearningUserEntity("seed-user-%02d".formatted(number)));
        }
        return learningUserRepository.saveAll(users);
    }

    private ProblemEntity saveMultipleChoiceProblem(ChapterEntity chapter, String content, String explanation,
                                                    List<Integer> answerNumbers, String... choices) {
        List<ProblemChoiceEntity> choiceEntities = new ArrayList<>();
        for (int index = 0; index < choices.length; index++) {
            choiceEntities.add(new ProblemChoiceEntity(index + 1, choices[index]));
        }
        return problemRepository.save(new ProblemEntity(
                chapter,
                ProblemType.MULTIPLE_CHOICE,
                content,
                explanation,
                answerNumbers,
                null,
                choiceEntities
        ));
    }

    private ProblemEntity saveSubjectiveProblem(ChapterEntity chapter, String content, String explanation, String answerText) {
        return problemRepository.save(new ProblemEntity(
                chapter,
                ProblemType.SUBJECTIVE,
                content,
                explanation,
                List.of(),
                answerText,
                List.of()
        ));
    }

    private void seedMultipleChoiceAttempts(ProblemEntity problem,
                                            List<LearningUserEntity> users,
                                            int correctCount,
                                            int partialCount,
                                            List<Integer> correctAnswers,
                                            List<Integer> partialAnswers,
                                            List<Integer> wrongAnswers,
                                            LocalDateTime startedAt) {
        List<ProblemAttemptEntity> attempts = new ArrayList<>();
        for (int index = 0; index < users.size(); index++) {
            if (index < correctCount) {
                attempts.add(new ProblemAttemptEntity(
                        users.get(index),
                        problem,
                        AnswerStatus.CORRECT,
                        correctAnswers,
                        null,
                        startedAt.plusMinutes(index)
                ));
                continue;
            }
            if (index < correctCount + partialCount) {
                attempts.add(new ProblemAttemptEntity(
                        users.get(index),
                        problem,
                        AnswerStatus.PARTIAL,
                        partialAnswers,
                        null,
                        startedAt.plusMinutes(index)
                ));
                continue;
            }
            attempts.add(new ProblemAttemptEntity(
                    users.get(index),
                    problem,
                    AnswerStatus.WRONG,
                    wrongAnswers,
                    null,
                    startedAt.plusMinutes(index)
            ));
        }
        problemAttemptRepository.saveAll(attempts);
        problem.initializeStatistics(attempts.size(), correctCount);
    }

    private void seedSubjectiveAttempt(ProblemEntity problem,
                                       LearningUserEntity user,
                                       AnswerStatus answerStatus,
                                       String subjectiveAnswer,
                                       LocalDateTime submittedAt) {
        problemAttemptRepository.save(new ProblemAttemptEntity(
                user,
                problem,
                answerStatus,
                List.of(),
                subjectiveAnswer,
                submittedAt
        ));
        long correctCount = answerStatus == AnswerStatus.CORRECT ? 1L : 0L;
        problem.initializeStatistics(1L, correctCount);
    }
}
