package com.sky.learning.problem;

import com.sky.learning.problem.application.ProblemPolicy;
import com.sky.learning.problem.application.port.in.GetProblemHistoryUseCase;
import com.sky.learning.problem.application.port.in.GetRandomProblemUseCase;
import com.sky.learning.problem.application.port.in.SkipProblemUseCase;
import com.sky.learning.problem.application.port.in.SubmitAnswerUseCase;
import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.application.port.out.LoadProblemCorrectRatePort;
import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.application.port.out.RecordProblemStatisticsPort;
import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.application.usecase.GetProblemHistoryService;
import com.sky.learning.problem.application.usecase.GetRandomProblemService;
import com.sky.learning.problem.application.usecase.SkipProblemService;
import com.sky.learning.problem.application.usecase.SubmitAnswerService;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(scanBasePackages = "com.sky.learning.problem")
public class ApplicationIntegrationTestConfiguration {

    @Bean
    public ProblemPolicy problemPolicy() {
        return new ProblemPolicy(30);
    }

    @Bean
    public GetRandomProblemUseCase getRandomProblemUseCase(UserChapterValidationPort userChapterValidationPort,
                                                           LoadProblemCorrectRatePort loadProblemCorrectRatePort,
                                                           ProblemPolicy problemPolicy,
                                                           ProblemLoadPort problemLoadPort,
                                                           ChapterProgressPort chapterProgressPort) {
        return new GetRandomProblemService(
                userChapterValidationPort,
                loadProblemCorrectRatePort,
                problemPolicy,
                problemLoadPort,
                chapterProgressPort
        );
    }

    @Bean
    public SkipProblemUseCase skipProblemUseCase(UserChapterValidationPort userChapterValidationPort,
                                                 ProblemLoadPort problemLoadPort,
                                                 ProblemAttemptPort problemAttemptPort,
                                                 ChapterProgressPort chapterProgressPort) {
        return new SkipProblemService(userChapterValidationPort, problemLoadPort, problemAttemptPort, chapterProgressPort);
    }

    @Bean
    public SubmitAnswerUseCase submitAnswerUseCase(UserChapterValidationPort userChapterValidationPort,
                                                   ProblemLoadPort problemLoadPort,
                                                   ProblemAttemptPort problemAttemptPort,
                                                   ChapterProgressPort chapterProgressPort,
                                                   RecordProblemStatisticsPort recordProblemStatisticsPort) {
        return new SubmitAnswerService(
                userChapterValidationPort,
                problemLoadPort,
                problemAttemptPort,
                chapterProgressPort,
                recordProblemStatisticsPort
        );
    }

    @Bean
    public GetProblemHistoryUseCase getProblemHistoryUseCase(UserChapterValidationPort userChapterValidationPort,
                                                             LoadProblemCorrectRatePort loadProblemCorrectRatePort,
                                                             ProblemPolicy problemPolicy,
                                                             ProblemLoadPort problemLoadPort,
                                                             ProblemAttemptPort problemAttemptPort) {
        return new GetProblemHistoryService(
                userChapterValidationPort,
                loadProblemCorrectRatePort,
                problemPolicy,
                problemLoadPort,
                problemAttemptPort
        );
    }
}
