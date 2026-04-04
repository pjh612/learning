package com.sky.learning.problem.common.exception;

public enum ErrorCode {
    USER_NOT_FOUND("사용자를 찾을 수 없습니다."),
    CHAPTER_NOT_FOUND("단원을 찾을 수 없습니다."),
    PROBLEM_NOT_FOUND("문제를 찾을 수 없습니다."),
    PROBLEM_HISTORY_NOT_FOUND("해당 문제에 대한 풀이 이력이 없습니다."),
    PROBLEM_STATISTICS_NOT_FOUND("문제 통계를 찾을 수 없습니다."),
    PROBLEM_ALREADY_SUBMITTED("이미 제출한 문제입니다."),
    NO_AVAILABLE_PROBLEM("해당 단원에서 더 이상 제공할 문제가 없습니다."),
    INVALID_ANSWER("잘못된 답안 형식입니다."),
    DOMAIN_INVARIANT_VIOLATION("도메인 불변식이 깨졌습니다."),
    VALIDATION_ERROR("잘못된 요청입니다.");

    private final String defaultMessage;

    ErrorCode(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
