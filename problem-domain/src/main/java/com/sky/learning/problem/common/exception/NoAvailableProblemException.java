package com.sky.learning.problem.common.exception;

public class NoAvailableProblemException extends NotFoundException {

    public NoAvailableProblemException(String message) {
        super(ErrorCode.NO_AVAILABLE_PROBLEM, message);
    }

    public NoAvailableProblemException() {
        super(ErrorCode.NO_AVAILABLE_PROBLEM);
    }
}
