package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.Transaction;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TransactionResponse(
        Long id,
        String user,
        BigDecimal amount,
        String type,
        OffsetDateTime timestamp,
        String description,
        String beneficiary,
        String seller
) {
    public static TransactionResponse fromEntity(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getUser() == null ? null : transaction.getUser().getFullName(),
                transaction.getAmount(),
                transaction.getTransactionType(),
                transaction.getTimestamp(),
                transaction.getDescription(),
                transaction.getBeneficiary() == null ? null : transaction.getBeneficiary().getFullName(),
                transaction.getSeller() == null ? null : transaction.getSeller().getFullName()
        );
    }
}

