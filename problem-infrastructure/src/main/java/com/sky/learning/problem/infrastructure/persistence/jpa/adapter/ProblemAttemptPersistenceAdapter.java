package com.sky.learning.problem.infrastructure.persistence.jpa.adapter;

import com.sky.learning.problem.application.port.out.ProblemAttemptPort;
import com.sky.learning.problem.common.exception.ConflictException;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.ProblemAttempt;
import com.sky.learning.problem.infrastructure.persistence.jpa.mapper.ProblemPersistenceMapper;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemAttemptJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.ProblemJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ProblemAttemptPersistenceAdapter implements ProblemAttemptPort {

    private final ProblemAttemptJpaRepository problemAttemptRepository;
    private final LearningUserJpaRepository learningUserRepository;
    private final ProblemJpaRepository problemRepository;
    private final ProblemPersistenceMapper problemPersistenceMapper;

    public ProblemAttemptPersistenceAdapter(ProblemAttemptJpaRepository problemAttemptRepository,
                                            LearningUserJpaRepository learningUserRepository,
                                            ProblemJpaRepository problemRepository,
                                            ProblemPersistenceMapper problemPersistenceMapper) {
        this.problemAttemptRepository = problemAttemptRepository;
        this.learningUserRepository = learningUserRepository;
        this.problemRepository = problemRepository;
        this.problemPersistenceMapper = problemPersistenceMapper;
    }

    @Override
    public Optional<ProblemAttempt> loadProblemAttempt(Long userId, Long problemId) {
        return problemAttemptRepository.findByUser_IdAndProblem_Id(userId, problemId)
                .map(problemPersistenceMapper::toDomainProblemAttempt);
    }

    @Override
    public boolean existsProblemAttempt(Long userId, Long problemId) {
        return problemAttemptRepository.existsByUser_IdAndProblem_Id(userId, problemId);
    }

    @Override
    public void saveProblemAttempt(ProblemAttempt problemAttempt) {
        try {
            problemAttemptRepository.saveAndFlush(problemPersistenceMapper.toProblemAttemptEntity(
                    problemAttempt,
                    loadUser(problemAttempt.userId().value()),
                    loadProblemEntity(problemAttempt.problemId().value())
            ));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException(ErrorCode.PROBLEM_ALREADY_SUBMITTED, "이미 제출한 문제입니다.");
        }
    }

    private LearningUserEntity loadUser(Long userId) {
        return learningUserRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다. id=" + userId));
    }

    private ProblemEntity loadProblemEntity(Long problemId) {
        return problemRepository.findDetailedById(problemId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.PROBLEM_NOT_FOUND, "문제를 찾을 수 없습니다. id=" + problemId));
    }
}
