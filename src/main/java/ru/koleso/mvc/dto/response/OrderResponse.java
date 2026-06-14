package ru.koleso.mvc.dto.response;

import ru.koleso.mvc.model.Status;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderResponse(
        Status status,
        UUID userId,
        BigDecimal amount,
        String products
) {
}
