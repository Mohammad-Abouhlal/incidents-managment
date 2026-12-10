package com.csv.csvimport.common;

import com.csv.csvimport.integration.ExternalApiException;
import feign.FeignException;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final MessageSource messages;

    public GlobalExceptionHandler(MessageSource messages) {
        this.messages = messages;
    }

    @ExceptionHandler(ExternalApiException.class)
    ProblemDetail externalApi(ExternalApiException ex, Locale locale) {
        String text = resolve(ex.getMessageCode(), ex.getMessageArguments(), locale);
        return problem(HttpStatus.BAD_GATEWAY, text, "external-api-error");
    }

    @ExceptionHandler(FeignException.class)
    ProblemDetail feign(FeignException ex, Locale locale) {
        return problem(HttpStatus.BAD_GATEWAY,
                resolve("error.external.api.status", new Object[]{ex.status()}, locale),
                "external-api-status");
    }

    @ExceptionHandler(IllegalStateException.class)
    ProblemDetail illegalState(IllegalStateException ex, Locale locale) {
        return problem(HttpStatus.CONFLICT, resolve(ex.getMessage(), new Object[0], locale), "invalid-state");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ProblemDetail invalidArgument(IllegalArgumentException ex, Locale locale) {
        return problem(HttpStatus.BAD_REQUEST,
                resolve(ex.getMessage(), new Object[0], locale), "invalid-request");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validation(MethodArgumentNotValidException ex, Locale locale) {
        String text = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> resolve(error.getDefaultMessage(), new Object[0], locale))
                .orElse(resolve("error.validation", new Object[0], locale));
        return problem(HttpStatus.BAD_REQUEST, text, "validation-error");
    }

    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail missing(NoSuchElementException ex, Locale locale) {
        return problem(HttpStatus.NOT_FOUND,
                resolve("error.not-found", new Object[]{ex.getMessage()}, locale), "resource-not-found");
    }

    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail credentials(BadCredentialsException ex, Locale locale) {
        return problem(HttpStatus.UNAUTHORIZED,
                resolve("error.authentication.invalid", new Object[0], locale), "invalid-credentials");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail denied(AccessDeniedException ex, Locale locale) {
        return problem(HttpStatus.FORBIDDEN,
                resolve("error.access-denied", new Object[0], locale), "access-denied");
    }

    private String resolve(String code, Object[] arguments, Locale locale) {
        return messages.getMessage(code, arguments, code, locale);
    }

    private ProblemDetail problem(HttpStatus status, String text, String titleCode) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(status, text);
        detail.setTitle(resolve(titleCode, new Object[0], Locale.GERMANY));
        return detail;
    }
}

