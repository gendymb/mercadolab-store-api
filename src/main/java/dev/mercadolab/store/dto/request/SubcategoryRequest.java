package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubcategoryRequest(
    @NotBlank
    @NotNull
    String subcategory,

    @NotNull
    Long categoryId
) {}

