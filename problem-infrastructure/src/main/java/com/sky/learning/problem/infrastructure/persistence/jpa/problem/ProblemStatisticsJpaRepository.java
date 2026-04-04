package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProblemStatisticsJpaRepository extends JpaRepository<ProblemStatisticsEntity, Long> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update ProblemStatisticsEntity ps
            set ps.submittedUserCount = ps.submittedUserCount + :submittedIncrement,
                ps.correctUserCount = ps.correctUserCount + :correctIncrement
            where ps.problemId = :problemId
            """)
    int incrementCounts(@Param("problemId") Long problemId, @Param("submittedIncrement") long submittedIncrement,
                        @Param("correctIncrement") long correctIncrement);
}
