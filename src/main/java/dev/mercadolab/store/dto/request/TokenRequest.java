package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TokenRequest(
        @NotBlank(message = "Token is required")
        @NotNull
        String token
) {}

