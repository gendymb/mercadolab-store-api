package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.GenericProduct;

public record GenericProductShortResponse(
        Long id,
        String name
) {
    public static GenericProductShortResponse fromEntity(GenericProduct genericProduct) {
        return new GenericProductShortResponse(
                genericProduct.getId(),
                genericProduct.getName()
        );
    }
}

