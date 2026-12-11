package dev.mercadolab.store.dto;

import jakarta.validation.constraints.NotBlank;

public record UserFilter(

        @NotBlank
        String name,

        @NotBlank
        String role
) {}

