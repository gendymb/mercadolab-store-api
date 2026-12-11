package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.User;

import java.time.OffsetDateTime;

public record AuthUserResponse(
        String firstName,
        String lastName,
        String email,
        String ci,
        String phoneNumber,
        OffsetDateTime registeredAt
) {
    public static AuthUserResponse fromEntity(User user) {
        return new AuthUserResponse(
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getCi(),
                user.getPhoneNumber(),
                user.getTimestamp()
        );
    }
}

