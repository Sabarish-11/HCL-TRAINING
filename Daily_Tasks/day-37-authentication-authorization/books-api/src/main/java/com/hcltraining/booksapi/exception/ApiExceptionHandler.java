package com.hcltraining.booksapi.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import com.hcltraining.booksapi.exception.BookUnavailableException;
import com.hcltraining.booksapi.exception.BookConflictException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(BookHasBorrowingHistoryException.class)
    ProblemDetail handleBorrowingHistory(BookHasBorrowingHistoryException exception,
                                         HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Book has borrowing history", request,
                exception.getMessage());
    }

    @ExceptionHandler(BookUnavailableException.class)
    ProblemDetail handleUnavailable(BookUnavailableException exception,
                                    HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "No copies available", request,
                exception.getMessage());
    }

    @ExceptionHandler(BookConflictException.class)
    ProblemDetail handleConflict(BookConflictException exception,
                                 HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Inventory changed", request,
                exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException exception,
                                   HttpServletRequest request) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST,
                "Request validation failed", request,
                "One or more request fields are invalid.");
        List<Map<String, String>> errors = exception.getBindingResult()
                .getFieldErrors().stream()
                .map(this::fieldError)
                .toList();
        problem.setProperty("fieldErrors", errors);
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail handleUnreadable(HttpMessageNotReadableException exception,
                                   HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Malformed request", request,
                "Request body is missing or contains invalid JSON.");
    }

    private Map<String, String> fieldError(FieldError error) {
        return Map.of("field", error.getField(), "message",
                error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage());
    }

    private ProblemDetail problem(HttpStatus status, String title,
                                  HttpServletRequest request, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("about:blank"));
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
