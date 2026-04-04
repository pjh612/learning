package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;

public final class ChapterProgress {

    private final UserId userId;
    private final ChapterId chapterId;
    private ProblemId lastSkippedProblemId;

    public ChapterProgress(UserId userId, ChapterId chapterId) {
        this(userId, chapterId, null);
    }

    public ChapterProgress(UserId userId, ChapterId chapterId, ProblemId lastSkippedProblemId) {
        if (userId == null) {
            throw new DomainInvariantViolationException("userId는 비어 있을 수 없습니다.");
        }
        if (chapterId == null) {
            throw new DomainInvariantViolationException("chapterId는 비어 있을 수 없습니다.");
        }
        this.userId = userId;
        this.chapterId = chapterId;
        this.lastSkippedProblemId = lastSkippedProblemId;
    }

    public void skip(ProblemId problemId) {
        if (problemId == null) {
            throw new DomainInvariantViolationException("problemId는 비어 있을 수 없습니다.");
        }
        this.lastSkippedProblemId = problemId;
    }

    public ProblemId lastSkippedProblemId() {
        return lastSkippedProblemId;
    }

    public void clearLastSkippedProblemId() {
        this.lastSkippedProblemId = null;
    }

    public UserId userId() {
        return userId;
    }

    public ChapterId chapterId() {
        return chapterId;
    }
}
