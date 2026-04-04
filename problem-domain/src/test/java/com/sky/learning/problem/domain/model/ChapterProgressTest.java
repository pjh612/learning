package com.sky.learning.problem.domain.model;

import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.model.vo.ChapterId;
import com.sky.learning.problem.domain.model.vo.ProblemId;
import com.sky.learning.problem.domain.model.vo.UserId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ChapterProgressTest {

    @Test
    @DisplayName("단원 진행 상태는 스킵한 문제를 저장하고 다음 조회 전에 초기화할 수 있다")
    void shouldStoreAndClearLastSkippedProblemId() {
        ChapterProgress progress = new ChapterProgress(new UserId(1L), new ChapterId(2L));

        progress.skip(new ProblemId(3L));
        assertThat(progress.lastSkippedProblemId()).isEqualTo(new ProblemId(3L));

        progress.clearLastSkippedProblemId();
        assertThat(progress.lastSkippedProblemId()).isNull();
    }

    @Test
    @DisplayName("단원 진행 상태는 사용자와 단원이 반드시 필요하고 null 문제를 스킵할 수 없다")
    void shouldThrowWhenChapterProgressInvariantIsBroken() {
        assertThatThrownBy(() -> new ChapterProgress(null, new ChapterId(2L)))
                .isInstanceOf(DomainInvariantViolationException.class)
                .hasMessage("userId는 비어 있을 수 없습니다.");

        assertThatThrownBy(() -> new ChapterProgress(new UserId(1L), null))
                .isInstanceOf(DomainInvariantViolationException.class)
                .hasMessage("chapterId는 비어 있을 수 없습니다.");

        ChapterProgress progress = new ChapterProgress(new UserId(1L), new ChapterId(2L));
        assertThatThrownBy(() -> progress.skip(null))
                .isInstanceOf(DomainInvariantViolationException.class)
                .hasMessage("problemId는 비어 있을 수 없습니다.");
    }
}
