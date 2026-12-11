package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.User;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record AuthBuyerResponse(
        String firstName,
        String lastName,
        String email,
        String ci,
        String phoneNumber,
        BigDecimal credit,
        OffsetDateTime registeredAt,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        Long activeBeneficiaries,
        Long monthTransactions,
        List<TransactionResponse> transactionHistory
) {
    public static AuthBuyerResponse fromEntity(User buyer, BigDecimal totalDebit,
                                               BigDecimal totalCredit, Long activeBeneficiaries,
                                               Long monthTransactions, List<TransactionResponse> transactionHistory) {
        return new AuthBuyerResponse(
                buyer.getFirstName(),
                buyer.getLastName(),
                buyer.getEmail(),
                buyer.getCi(),
                buyer.getPhoneNumber(),
                buyer.getCredit(),
                buyer.getTimestamp(),
                totalDebit,
                totalCredit,
                activeBeneficiaries,
                monthTransactions,
                transactionHistory
        );
    }
}

