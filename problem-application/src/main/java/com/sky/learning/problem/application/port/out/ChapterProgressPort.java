package com.sky.learning.problem.application.port.out;

import com.sky.learning.problem.domain.model.ChapterProgress;

public interface ChapterProgressPort {

    ChapterProgress loadOrCreateChapterProgress(Long userId, Long chapterId);

    void saveChapterProgress(ChapterProgress chapterProgress);
}
