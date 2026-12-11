package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record GenericProductRequest(
    @NotBlank
    @NotNull
    String name,

    @NotBlank
    String description,

    @NotNull
    String image,

    @NotNull
    Boolean isFeatured,

    @NotNull
    Boolean isVisible,

    Long subcategoryId
) {}

