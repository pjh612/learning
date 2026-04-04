package com.sky.learning.problem.infrastructure.persistence.jpa.chapter;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChapterJpaRepository extends JpaRepository<ChapterEntity, Long> {
}
