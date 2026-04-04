package com.sky.learning.problem.domain.exception;

import com.sky.learning.problem.common.exception.ErrorCode;

public abstract class DomainValidationException extends RuntimeException {

    private final ErrorCode errorCode;

    protected DomainValidationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected DomainValidationException(ErrorCode errorCode) {
        this(errorCode, errorCode.defaultMessage());
    }

    public ErrorCode errorCode() {
        return errorCode;
    }

    public String code() {
        return errorCode.name();
    }
}
