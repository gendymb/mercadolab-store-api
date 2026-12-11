package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record DebitTransactionRequest(

        @NotNull
        Long buyerId,

        @NotNull
        Long beneficiaryId,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotNull
        @NotBlank
        String description
) {}

