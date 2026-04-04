package com.sky.learning.problem.domain.exception;

import com.sky.learning.problem.common.exception.ErrorCode;

public class DomainInvariantViolationException extends RuntimeException {

    private final ErrorCode errorCode;

    public DomainInvariantViolationException(String message) {
        super(message);
        this.errorCode = ErrorCode.DOMAIN_INVARIANT_VIOLATION;
    }

    public ErrorCode errorCode() {
        return errorCode;
    }
}
