package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.User;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String role,
        BigDecimal credit,
        String ci,
        String phoneNumber,
        Boolean isEnabled,
        OffsetDateTime registeredAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCredit(),
                user.getCi(),
                user.getPhoneNumber(),
                user.getIsEnabled(),
                user.getTimestamp()
        );
    }
}

