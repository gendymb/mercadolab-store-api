package dev.mercadolab.store.dto;

import dev.mercadolab.store.domain.model.Subcategory;

public record SubcategoryDTO(
        Long id,
        String name,
        Long categoryId
) {
    public static SubcategoryDTO fromEntity(Subcategory subcategory) {
        return new SubcategoryDTO(
                subcategory.getId(),
                subcategory.getName(),
                subcategory.getCategory().getId()
        );
    }
}

