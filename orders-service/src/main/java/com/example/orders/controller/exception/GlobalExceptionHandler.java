package com.example.orders.controller.exception;

import com.example.orders.core.exceptions.BusinessRuleException;
import com.example.orders.core.exceptions.OrdersException;
import com.example.orders.core.exceptions.ProviderUnavailableException;
import com.example.orders.core.exceptions.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns our exceptions into HTTP answers, all in the same shape: status, detail and code. */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(ResourceNotFoundException error) {
        return problem(HttpStatus.NOT_FOUND, error);
    }

    @ExceptionHandler
    ProblemDetail handle(BusinessRuleException error) {
        return problem(HttpStatus.CONFLICT, error);
    }

    @ExceptionHandler
    ProblemDetail handle(ProviderUnavailableException error) {
        log.error(error.getMessage(), error);
        return problem(HttpStatus.SERVICE_UNAVAILABLE, error);
    }

    private static ProblemDetail problem(HttpStatus status, OrdersException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, error.getMessage());
        problem.setProperty("code", error.getCode());
        return problem;
    }
}
