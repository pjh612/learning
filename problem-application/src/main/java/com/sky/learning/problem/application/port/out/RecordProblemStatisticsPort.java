package com.sky.learning.problem.application.port.out;

import com.sky.learning.problem.domain.model.AnswerStatus;

public interface RecordProblemStatisticsPort {

    void recordSubmissionStatistics(Long problemId, AnswerStatus answerStatus);
}
