package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Getter
@Table(name = "problem_statistics")
public class ProblemStatisticsEntity {

    @Id
    private Long problemId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id")
    private ProblemEntity problem;

    @Column(nullable = false)
    private long submittedUserCount;

    @Column(nullable = false)
    private long correctUserCount;

    protected ProblemStatisticsEntity() {
    }

    public ProblemStatisticsEntity(ProblemEntity problem) {
        this(problem, 0L, 0L);
    }

    public ProblemStatisticsEntity(ProblemEntity problem, long submittedUserCount, long correctUserCount) {
        this.problem = problem;
        this.submittedUserCount = submittedUserCount;
        this.correctUserCount = correctUserCount;
    }

    public void initializeCounts(long submittedUserCount, long correctUserCount) {
        this.submittedUserCount = submittedUserCount;
        this.correctUserCount = correctUserCount;
    }
}
