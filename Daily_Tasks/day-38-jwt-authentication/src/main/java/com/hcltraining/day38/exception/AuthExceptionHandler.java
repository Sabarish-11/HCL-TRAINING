package com.hcltraining.day38.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalid(IllegalArgumentException exception, HttpServletRequest request) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(
                exception.getMessage() != null && exception.getMessage().contains("expired")
                        ? HttpStatus.GONE : HttpStatus.UNAUTHORIZED,
                exception.getMessage());
        detail.setType(URI.create("about:blank"));
        detail.setTitle("Authentication rejected");
        detail.setInstance(URI.create(request.getRequestURI()));
        return detail;
    }
}
