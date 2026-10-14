package ru.koleso.mvc.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record OrderRequest(
        @NotNull
        UUID userId,

        @NotBlank
        String products
) {
}
