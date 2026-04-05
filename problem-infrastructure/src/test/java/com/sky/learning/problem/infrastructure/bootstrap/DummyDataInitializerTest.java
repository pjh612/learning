package com.sky.learning.problem.infrastructure.bootstrap;

import com.sky.learning.problem.InfrastructureIntegrationTestConfiguration;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemAttemptJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemStatisticsJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = InfrastructureIntegrationTestConfiguration.class, properties = "app.dummy-data.enabled=true")
class DummyDataInitializerTest {

    @Autowired
    private DummyDataInitializer dummyDataInitializer;

    @Autowired
    private LearningUserJpaRepository learningUserRepository;

    @Autowired
    private ChapterJpaRepository chapterRepository;

    @Autowired
    private ProblemJpaRepository problemRepository;

    @Autowired
    private ProblemAttemptJpaRepository problemAttemptRepository;

    @Autowired
    private ProblemStatisticsJpaRepository problemStatisticsRepository;

    @Test
    @DisplayName("더미 데이터 초기화는 기동 시 1회 수행되고 중복 적재를 건너뛴다")
    void shouldInitializeDummyDataOnStartupAndSkipDuplicateSeeding() {
        assertThat(learningUserRepository.count()).isEqualTo(35L);
        assertThat(chapterRepository.count()).isEqualTo(2L);
        assertThat(problemRepository.count()).isEqualTo(6L);
        assertThat(problemAttemptRepository.count()).isEqualTo(43L);
        assertThat(problemStatisticsRepository.count()).isEqualTo(6L);

        dummyDataInitializer.run(new DefaultApplicationArguments());

        assertThat(learningUserRepository.count()).isEqualTo(35L);
        assertThat(chapterRepository.count()).isEqualTo(2L);
        assertThat(problemRepository.count()).isEqualTo(6L);
        assertThat(problemAttemptRepository.count()).isEqualTo(43L);
        assertThat(problemStatisticsRepository.count()).isEqualTo(6L);
    }
}
