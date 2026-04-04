package com.sky.learning.problem.application.dto.query;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemCorrectRateSummaryTest {

    @Test
    @DisplayName("정답률은 최소 제출 인원 미만이면 null이고 기준 이상이면 반올림한다")
    void shouldReturnNullBelowThresholdAndRoundedRateAtThreshold() {
        ProblemCorrectRateSummary belowThreshold = new ProblemCorrectRateSummary(1L, 29L, 20L);
        ProblemCorrectRateSummary atThreshold = new ProblemCorrectRateSummary(1L, 30L, 20L);

        assertThat(belowThreshold.correctRate(30)).isNull();
        assertThat(atThreshold.correctRate(30)).isEqualTo(67);
    }
}
