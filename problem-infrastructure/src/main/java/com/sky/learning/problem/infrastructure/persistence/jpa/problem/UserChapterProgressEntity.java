package com.sky.learning.problem.infrastructure.persistence.jpa.problem;

import com.sky.learning.problem.infrastructure.persistence.jpa.chapter.ChapterEntity;
import com.sky.learning.problem.infrastructure.persistence.jpa.user.LearningUserEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Getter
@Table(
        name = "user_chapter_progress",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_chapter_progress", columnNames = {"user_id", "chapter_id"})
        }
)
public class UserChapterProgressEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private LearningUserEntity user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    private ChapterEntity chapter;

    private Long lastSkippedProblemId;

    protected UserChapterProgressEntity() {
    }

    public UserChapterProgressEntity(LearningUserEntity user, ChapterEntity chapter) {
        this.user = user;
        this.chapter = chapter;
    }

    public Long getUserId() {
        return user.getId();
    }

    public Long getChapterId() {
        return chapter.getId();
    }

    public void updateLastSkippedProblemId(Long problemId) {
        this.lastSkippedProblemId = problemId;
    }

    public void clearLastSkippedProblemId() {
        this.lastSkippedProblemId = null;
    }
}
