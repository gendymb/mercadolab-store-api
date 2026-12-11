package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.User;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record UserDetailsResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String role,
        BigDecimal credit,
        String ci,
        String phoneNumber,
        Boolean isEnabled,
        OffsetDateTime registeredAt,
        List<BeneficiaryResponse> beneficiaries,
        PageResponse<TransactionResponse> transactionHistory
) {
    public static UserDetailsResponse fromEntity(User user, List<BeneficiaryResponse> beneficiaries,
                                                 PageResponse<TransactionResponse> transactionHistory) {
        return new UserDetailsResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCredit(),
                user.getCi(),
                user.getPhoneNumber(),
                user.getIsEnabled(),
                user.getTimestamp(),
                beneficiaries,
                transactionHistory
        );
    }
}

