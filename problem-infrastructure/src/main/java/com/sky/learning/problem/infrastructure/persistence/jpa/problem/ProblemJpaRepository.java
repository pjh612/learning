package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProblemJpaRepository extends JpaRepository<ProblemEntity, Long> {

    boolean existsByIdAndChapter_Id(Long id, Long chapterId);

    @Query("""
            select count(p.id)
            from ProblemEntity p
            where p.chapter.id = :chapterId
              and (:excludedProblemId is null or p.id <> :excludedProblemId)
              and not exists (
                    select 1
                    from ProblemAttemptEntity pa
                    where pa.problem.id = p.id
                      and pa.user.id = :userId
              )
            """)
    long countAvailableProblems(@Param("chapterId") Long chapterId, @Param("userId") Long userId,
                                @Param("excludedProblemId") Long excludedProblemId);

    @Query("""
            select p.id
            from ProblemEntity p
            where p.chapter.id = :chapterId
              and (:excludedProblemId is null or p.id <> :excludedProblemId)
              and not exists (
                    select 1
                    from ProblemAttemptEntity pa
                    where pa.problem.id = p.id
                      and pa.user.id = :userId
              )
            order by p.id
            """)
    List<Long> findAvailableProblemIds(@Param("chapterId") Long chapterId, @Param("userId") Long userId,
                                       @Param("excludedProblemId") Long excludedProblemId, Pageable pageable);

    @EntityGraph(attributePaths = "choices")
    @Query("select p from ProblemEntity p where p.id = :id")
    Optional<ProblemEntity> findDetailedById(@Param("id") Long id);
}
