package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductRequest(

        @NotNull
        @NotBlank
        String name,

        @Positive
        @NotNull
        BigDecimal price,

        @PositiveOrZero
        @NotNull
        Integer quantity,

        @NotBlank
        @NotNull
        String unit,

        @NotNull
        Boolean isEnabled,

        Long genericProductId,
        Long subcategoryId
) {}

