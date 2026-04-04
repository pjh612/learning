package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Getter
@Table(name = "problem_choices")
public class ProblemChoiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private ProblemEntity problem;

    @Column(nullable = false)
    private Integer choiceNumber;

    @Column(nullable = false, length = 500)
    private String content;

    protected ProblemChoiceEntity() {
    }

    public ProblemChoiceEntity(Integer choiceNumber, String content) {
        this.choiceNumber = choiceNumber;
        this.content = content;
    }

    void assignProblem(ProblemEntity problem) {
        this.problem = problem;
    }

}
