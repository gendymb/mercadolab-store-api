package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AuthUserRequest(
        @NotBlank(message = "First name is required")
        @NotNull
        String firstName,

        @NotBlank(message = "Last name is required")
        @NotNull
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        @NotNull
        String email,

        String ci,
        String phoneNumber
) {}

