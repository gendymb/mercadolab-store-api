package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.Beneficiary;

import java.time.OffsetDateTime;

public record BeneficiaryResponse(
        Long id,
        String firstName,
        String lastName,
        String ci,
        Boolean isActive,
        OffsetDateTime registeredAt
) {
    public static BeneficiaryResponse fromEntity(Beneficiary beneficiary) {
        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getFirstName(),
                beneficiary.getLastName(),
                beneficiary.getCi(),
                beneficiary.getIsActive(),
                beneficiary.getTimestamp()
        );
    }
}

