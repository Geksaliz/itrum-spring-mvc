package ru.koleso.mvc.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.koleso.mvc.dto.exception.ApiErrorResponse;
import ru.koleso.mvc.dto.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.*;
import static ru.koleso.mvc.dto.exception.ErrorCode.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(
            Exception ex,
            HttpServletRequest request
    ) {
        return build(
                INVALID_REQUEST,
                "Unexpected error",
                INTERNAL_SERVER_ERROR,
                request.getRequestURI()
        );
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(
            Exception ex,
            HttpServletRequest request
    ) {
        return build(
                ENTITY_NOT_FOUND,
                "Entity not found",
                NOT_FOUND,
                request.getRequestURI()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        final String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return build(
                VALIDATION_ERROR,
                errorMessage,
                BAD_REQUEST,
                request.getRequestURI()
        );
    }

    private ResponseEntity<ApiErrorResponse> build(
            ErrorCode code,
            String message,
            HttpStatus status,
            String path
    ) {
        return ResponseEntity.status(status).body(
                new ApiErrorResponse(
                        code.name(),
                        message,
                        path,
                        LocalDateTime.now()
                )
        );
    }
}
