package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserChapterProgressJpaRepository extends JpaRepository<UserChapterProgressEntity, Long> {

    Optional<UserChapterProgressEntity> findByUser_IdAndChapter_Id(Long userId, Long chapterId);
}
