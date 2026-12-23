package ch.sthomas.sonar.protocol.ws.advice;

import jakarta.validation.ConstraintViolationException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Stream;

@ControllerAdvice
public class WsExceptionHandling extends ResponseEntityExceptionHandler
        implements GameExceptionHandling {
    private record Violation(String field, String message) {}

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException exception,
            final HttpHeaders headers,
            final HttpStatusCode status,
            final WebRequest request) {
        addViolations(
                exception.getBody(),
                exception.getFieldErrors().stream()
                        .map(e -> new Violation(e.getField(), e.getDefaultMessage())));
        return super.handleMethodArgumentNotValid(exception, headers, status, request);
    }

    @ExceptionHandler
    ProblemDetail handleConstraintViolation(final ConstraintViolationException exception) {
        return addViolations(
                ProblemDetail.forStatus(HttpStatus.BAD_REQUEST),
                exception.getConstraintViolations().stream()
                        .map(v -> new Violation(v.getPropertyPath().toString(), v.getMessage())));
    }

    @ExceptionHandler
    ProblemDetail handleAuthentication(final AuthenticationException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handleAccessDenied(final AccessDeniedException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, exception.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handleOther(final Throwable exception) {
        logger.error("Internal Server Error", exception);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
    }

    private static ProblemDetail addViolations(
            final ProblemDetail problem, final Stream<Violation> violations) {
        problem.setTitle("Constraint Violation");
        problem.setProperty("violations", violations.toList());
        return problem;
    }
}
