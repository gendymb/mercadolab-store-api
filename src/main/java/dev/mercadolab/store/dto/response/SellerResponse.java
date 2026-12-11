package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.User;

public record SellerResponse(
        Long id,
        String fullName
) {

    public static SellerResponse fromEntity(User user) {
        return new SellerResponse(
                user.getId(),
                user.getFullName()
        );
    }
}

