package com.sky.learning.problem.infrastructure.persistence.jpa.adapter;

import com.sky.learning.problem.application.port.out.ChapterProgressPort;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.common.exception.NotFoundException;
import com.sky.learning.problem.domain.model.ChapterProgress;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.mapper.ProblemPersistenceMapper;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.UserChapterProgressEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.problem.UserChapterProgressJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ChapterProgressPersistenceAdapter implements ChapterProgressPort {

    private final UserChapterProgressJpaRepository userChapterProgressRepository;
    private final LearningUserJpaRepository learningUserRepository;
    private final ChapterJpaRepository chapterRepository;
    private final ProblemPersistenceMapper problemPersistenceMapper;

    public ChapterProgressPersistenceAdapter(UserChapterProgressJpaRepository userChapterProgressRepository,
                                             LearningUserJpaRepository learningUserRepository,
                                             ChapterJpaRepository chapterRepository,
                                             ProblemPersistenceMapper problemPersistenceMapper) {
        this.userChapterProgressRepository = userChapterProgressRepository;
        this.learningUserRepository = learningUserRepository;
        this.chapterRepository = chapterRepository;
        this.problemPersistenceMapper = problemPersistenceMapper;
    }

    @Override
    public ChapterProgress loadOrCreateChapterProgress(Long userId, Long chapterId) {
        return problemPersistenceMapper.toDomainChapterProgress(findOrCreateChapterProgressEntity(userId, chapterId));
    }

    @Override
    public void saveChapterProgress(ChapterProgress chapterProgress) {
        UserChapterProgressEntity entity = findOrCreateChapterProgressEntity(
                chapterProgress.userId().value(),
                chapterProgress.chapterId().value()
        );
        problemPersistenceMapper.applyChapterProgress(entity, chapterProgress);
    }

    private UserChapterProgressEntity findOrCreateChapterProgressEntity(Long userId, Long chapterId) {
        Optional<UserChapterProgressEntity> progress = userChapterProgressRepository.findByUser_IdAndChapter_Id(userId, chapterId);
        if (progress.isPresent()) {
            return progress.get();
        }

        try {
            return userChapterProgressRepository.saveAndFlush(new UserChapterProgressEntity(
                    loadUser(userId),
                    loadChapter(chapterId)
            ));
        } catch (DataIntegrityViolationException exception) {
            return userChapterProgressRepository.findByUser_IdAndChapter_Id(userId, chapterId)
                    .orElseThrow(() -> exception);
        }
    }

    private LearningUserEntity loadUser(Long userId) {
        return learningUserRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다. id=" + userId));
    }

    private ChapterEntity loadChapter(Long chapterId) {
        return chapterRepository.findById(chapterId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.CHAPTER_NOT_FOUND, "단원을 찾을 수 없습니다. id=" + chapterId));
    }
}
