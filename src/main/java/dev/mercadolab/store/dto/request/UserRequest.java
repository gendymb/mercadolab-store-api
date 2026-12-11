package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UserRequest(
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

        @NotBlank(message = "Role is required")
        @Pattern(regexp = "admin|seller|manager|buyer")
        @NotNull
        String role,

        @NotNull
        Boolean isEnabled,

        String ci,
        String phoneNumber
) {}

