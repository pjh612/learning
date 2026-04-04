package com.sky.learning.problem.api.exception;

import com.sky.learning.problem.common.exception.BusinessException;
import com.sky.learning.problem.common.exception.ErrorCode;
import com.sky.learning.problem.domain.exception.DomainInvariantViolationException;
import com.sky.learning.problem.domain.exception.DomainValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final ErrorCodeHttpStatusMapper errorCodeHttpStatusMapper;

    public GlobalExceptionHandler(ErrorCodeHttpStatusMapper errorCodeHttpStatusMapper) {
        this.errorCodeHttpStatusMapper = errorCodeHttpStatusMapper;
    }

    @ExceptionHandler(DomainValidationException.class)
    public ProblemDetail handleDomainValidationException(DomainValidationException exception, HttpServletRequest request) {
        return problemDetail(errorCodeHttpStatusMapper.map(exception.errorCode()), exception.errorCode(), exception.getMessage(), request);
    }

    @ExceptionHandler(DomainInvariantViolationException.class)
    public ProblemDetail handleDomainInvariantViolationException(DomainInvariantViolationException exception, HttpServletRequest request) {
        return problemDetail(errorCodeHttpStatusMapper.map(exception.errorCode()), exception.errorCode(), exception.getMessage(), request);
    }

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException exception, HttpServletRequest request) {
        return problemDetail(errorCodeHttpStatusMapper.map(exception.errorCode()), exception.errorCode(), exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException exception, HttpServletRequest request) {
        FieldError fieldError = exception.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String message = fieldError == null ? "잘못된 요청입니다." : fieldError.getField() + ": " + fieldError.getDefaultMessage();
        return problemDetail(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, message, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(ConstraintViolationException exception, HttpServletRequest request) {
        return problemDetail(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR, exception.getMessage(), request);
    }

    private ProblemDetail problemDetail(HttpStatus status, ErrorCode errorCode, String detail, HttpServletRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setType(URI.create("about:blank"));
        problemDetail.setTitle(status.getReasonPhrase());
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("code", errorCode.name());
        return problemDetail;
    }
}
