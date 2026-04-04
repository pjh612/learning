package com.sky.learning.problem.infrastructure.persistence.jpa.adapter;

import com.sky.learning.problem.application.port.out.UserChapterValidationPort;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterJpaRepository;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class UserChapterValidationPersistenceAdapter implements UserChapterValidationPort {

    private final LearningUserJpaRepository learningUserRepository;
    private final ChapterJpaRepository chapterRepository;

    public UserChapterValidationPersistenceAdapter(LearningUserJpaRepository learningUserRepository,
                                                   ChapterJpaRepository chapterRepository) {
        this.learningUserRepository = learningUserRepository;
        this.chapterRepository = chapterRepository;
    }

    @Override
    public boolean existsUser(Long userId) {
        return learningUserRepository.existsById(userId);
    }

    @Override
    public boolean existsChapter(Long chapterId) {
        return chapterRepository.existsById(chapterId);
    }
}
