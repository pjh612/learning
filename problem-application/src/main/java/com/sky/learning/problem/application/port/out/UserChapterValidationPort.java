package com.sky.learning.problem.application.port.out;

public interface UserChapterValidationPort {

    boolean existsUser(Long userId);

    boolean existsChapter(Long chapterId);
}
