package com.sky.learning.problem.api.exception;

import com.sky.learning.problem.common.exception.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ErrorCodeHttpStatusMapper {

    public HttpStatus map(ErrorCode errorCode) {
        return switch (errorCode) {
            case USER_NOT_FOUND,
                 CHAPTER_NOT_FOUND,
                 PROBLEM_NOT_FOUND,
                 PROBLEM_HISTORY_NOT_FOUND,
                 NO_AVAILABLE_PROBLEM -> HttpStatus.NOT_FOUND;
            case PROBLEM_ALREADY_SUBMITTED -> HttpStatus.CONFLICT;
            case INVALID_ANSWER,
                 VALIDATION_ERROR -> HttpStatus.BAD_REQUEST;
            case PROBLEM_STATISTICS_NOT_FOUND,
                 DOMAIN_INVARIANT_VIOLATION -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
