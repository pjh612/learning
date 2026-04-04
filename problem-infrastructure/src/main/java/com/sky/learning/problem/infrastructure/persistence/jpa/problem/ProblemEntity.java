package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import com.sky.learning.problem.domain.model.ProblemType;
import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Table(
        name = "problems",
        indexes = {
                @Index(name = "idx_problems_chapter_id_id", columnList = "chapter_id,id")
        }
)
public class ProblemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    private ChapterEntity chapter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProblemType type;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(nullable = false, length = 2000)
    private String explanation;

    @Convert(converter = IntegerListConverter.class)
    @Column(name = "multiple_choice_answer_numbers", length = 100)
    private List<Integer> multipleChoiceAnswerNumbers = List.of();

    @Column(length = 500)
    private String subjectiveAnswerText;

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("choiceNumber asc")
    private List<ProblemChoiceEntity> choices = new ArrayList<>();

    @OneToOne(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, optional = false)
    private ProblemStatisticsEntity statistics;

    protected ProblemEntity() {
    }

    public ProblemEntity(ChapterEntity chapter, ProblemType type, String content, String explanation, List<Integer> multipleChoiceAnswerNumbers,
                         String subjectiveAnswerText, List<ProblemChoiceEntity> choices) {
        this.chapter = chapter;
        this.type = type;
        this.content = content;
        this.explanation = explanation;
        this.multipleChoiceAnswerNumbers = multipleChoiceAnswerNumbers == null
                ? List.of()
                : multipleChoiceAnswerNumbers.stream().sorted().toList();
        this.subjectiveAnswerText = subjectiveAnswerText;
        if (choices != null) {
            choices.forEach(this::addChoice);
        }
        this.statistics = new ProblemStatisticsEntity(this);
    }

    private void addChoice(ProblemChoiceEntity choice) {
        choice.assignProblem(this);
        this.choices.add(choice);
    }

    public List<Integer> getMultipleChoiceAnswerNumbers() {
        return List.copyOf(multipleChoiceAnswerNumbers);
    }

    public List<ProblemChoiceEntity> getChoices() {
        return List.copyOf(choices);
    }

    public void initializeStatistics(long submittedUserCount, long correctUserCount) {
        statistics.initializeCounts(submittedUserCount, correctUserCount);
    }
}
