package com.sky.learning.problem.infrastructure.persistence.jpa.adapter;

import com.sky.learning.problem.application.port.out.ProblemLoadPort;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.Problem;
import com.sky.learning.problem.infrastructure.persistence.jpa.mapper.ProblemPersistenceMapper;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemJpaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ProblemLoadPersistenceAdapter implements ProblemLoadPort {

    private final ProblemJpaRepository problemRepository;
    private final ProblemPersistenceMapper problemPersistenceMapper;

    public ProblemLoadPersistenceAdapter(ProblemJpaRepository problemRepository,
                                         ProblemPersistenceMapper problemPersistenceMapper) {
        this.problemRepository = problemRepository;
        this.problemPersistenceMapper = problemPersistenceMapper;
    }

    @Override
    public Problem loadProblem(Long problemId) {
        return problemPersistenceMapper.toDomainProblem(loadProblemEntity(problemId));
    }

    @Override
    public boolean existsProblemInChapter(Long chapterId, Long problemId) {
        return problemRepository.existsByIdAndChapter_Id(problemId, chapterId);
    }

    @Override
    public long countAvailableProblems(Long chapterId, Long userId, Long excludedProblemId) {
        return problemRepository.countAvailableProblems(chapterId, userId, excludedProblemId);
    }

    @Override
    public Optional<Problem> loadAvailableProblem(Long chapterId, Long userId, Long excludedProblemId, int offset) {
        return problemRepository.findAvailableProblemIds(
                chapterId,
                userId,
                excludedProblemId,
                PageRequest.of(offset, 1)
        ).stream()
                .findFirst()
                .map(this::loadProblem);
    }

    private ProblemEntity loadProblemEntity(Long problemId) {
        return problemRepository.findDetailedById(problemId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.PROBLEM_NOT_FOUND, "문제를 찾을 수 없습니다. id=" + problemId));
    }
}
