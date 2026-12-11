package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BeneficiaryRequest(

        @NotBlank(message = "First name is required")
        @NotNull
        String firstName,

        @NotBlank(message = "Last name is required")
        @NotNull
        String lastName,

        @NotBlank(message = "CI is required")
        @NotNull
        String ci
) {}

