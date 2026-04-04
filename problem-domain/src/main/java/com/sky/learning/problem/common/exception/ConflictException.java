package com.sky.learning.problem.common.exception;

public class ConflictException extends BusinessException {

    public ConflictException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public ConflictException(ErrorCode errorCode) {
        super(errorCode);
    }
}
