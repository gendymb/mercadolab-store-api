package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SetPasswordRequest(
        @NotNull
        @NotBlank(message = "New Password is required")
        String newPassword,

        @NotNull
        @NotBlank(message = "Confirm Password is required")
        String confirmPassword,

        @NotNull
        @NotBlank(message = "Old Password is required")
        String oldPassword,

        String token
) {}

