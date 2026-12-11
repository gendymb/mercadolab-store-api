package dev.mercadolab.store.dto;

import dev.mercadolab.store.domain.model.Category;

public record CategoryDTO(
        Long id,
        String name
) {
    public static CategoryDTO fromEntity(Category category) {
        return new CategoryDTO(category.getId(), category.getName());
    }
}

