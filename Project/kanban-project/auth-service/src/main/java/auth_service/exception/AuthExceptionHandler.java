package auth_service.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException exception, HttpServletRequest request) {
        List<Map<String, String>> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(),
                        "message", error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage()))
                .toList();
        ProblemDetail detail = problem(HttpStatus.BAD_REQUEST, "Request validation failed",
                "One or more request fields are invalid.", request);
        detail.setProperty("fieldErrors", errors);
        return detail;
    }

    @ExceptionHandler({DuplicateUserException.class})
    ProblemDetail duplicate(DuplicateUserException exception, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Duplicate user", exception.getMessage(), request);
    }

    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    ProblemDetail unauthenticated(Exception exception, HttpServletRequest request) {
        return problem(HttpStatus.UNAUTHORIZED, "Unauthorized",
                "Invalid username or password.", request);
    }

    @ExceptionHandler(InvalidUserStateException.class)
    ProblemDetail invalidState(InvalidUserStateException exception, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid user state", exception.getMessage(), request);
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    ProblemDetail invalidRefresh(InvalidRefreshTokenException exception, HttpServletRequest request) {
        HttpStatus status = exception.getMessage() != null
                && exception.getMessage().contains("expired")
                ? HttpStatus.GONE : HttpStatus.UNAUTHORIZED;
        return problem(status, "Invalid refresh token", exception.getMessage(), request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail,
                                  HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("about:blank"));
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
