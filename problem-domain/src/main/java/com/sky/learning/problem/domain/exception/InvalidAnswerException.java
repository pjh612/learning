package com.sky.learning.problem.domain.exception;

import com.sky.learning.problem.common.exception.ErrorCode;

public final class InvalidAnswerException extends DomainValidationException {

    public InvalidAnswerException(String message) {
        super(ErrorCode.INVALID_ANSWER, message);
    }

    public InvalidAnswerException() {
        super(ErrorCode.INVALID_ANSWER);
    }
}
