package com.sky.learning.problem.common.exception;

public class NotFoundException extends BusinessException {

    public NotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public NotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }
}
