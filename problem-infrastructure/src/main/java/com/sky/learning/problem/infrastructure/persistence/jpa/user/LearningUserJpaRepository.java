package com.sky.learning.problem.infrastructure.persistence.jpa.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningUserJpaRepository extends JpaRepository<LearningUserEntity, Long> {
}
