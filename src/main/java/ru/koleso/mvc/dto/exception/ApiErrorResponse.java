package ru.koleso.mvc.dto.exception;

import java.time.LocalDateTime;

public record ApiErrorResponse(
        String error,
        String message,
        String path,
        LocalDateTime timestamp
) {
}
