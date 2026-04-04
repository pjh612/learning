package com.sky.learning.problem.infrastructure.persistence.jpa.adapter;

import com.sky.learning.problem.application.port.out.LoadProblemCorrectRatePort;
import com.sky.learning.problem.application.port.out.RecordProblemStatisticsPort;
import com.sky.learning.problem.application.dto.query.ProblemCorrectRateSummary;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.AnswerStatus;
import com.sky.learning.problem.infrastructure.persistence.jpa.mapper.ProblemPersistenceMapper;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemStatisticsJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class ProblemStatisticsPersistenceAdapter implements LoadProblemCorrectRatePort, RecordProblemStatisticsPort {

    private final ProblemStatisticsJpaRepository problemStatisticsRepository;
    private final ProblemPersistenceMapper problemPersistenceMapper;

    public ProblemStatisticsPersistenceAdapter(ProblemStatisticsJpaRepository problemStatisticsRepository,
                                              ProblemPersistenceMapper problemPersistenceMapper) {
        this.problemStatisticsRepository = problemStatisticsRepository;
        this.problemPersistenceMapper = problemPersistenceMapper;
    }

    @Override
    public ProblemCorrectRateSummary loadProblemCorrectRateSummary(Long problemId) {
        return problemStatisticsRepository.findById(problemId)
                .map(problemPersistenceMapper::toProblemCorrectRateSummary)
                .orElseGet(() -> new ProblemCorrectRateSummary(problemId));
    }

    @Override
    public void recordSubmissionStatistics(Long problemId, AnswerStatus answerStatus) {
        long correctIncrement = answerStatus == AnswerStatus.CORRECT ? 1L : 0L;
        int updatedCount = problemStatisticsRepository.incrementCounts(problemId, 1L, correctIncrement);
        if (updatedCount == 0) {
            throw new NotFoundException(ErrorCode.PROBLEM_STATISTICS_NOT_FOUND, "문제 통계를 찾을 수 없습니다. problemId=" + problemId);
        }
    }
}
