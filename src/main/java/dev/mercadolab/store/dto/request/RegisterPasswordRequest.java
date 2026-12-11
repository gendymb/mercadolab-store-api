package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterPasswordRequest(
        @NotBlank
        @NotNull
        String token,

        @NotNull
        @NotBlank(message = "New Password is required")
        String newPassword,

        @NotNull
        @NotBlank(message = "Confirm Password is required")
        String confirmPassword
) {}

