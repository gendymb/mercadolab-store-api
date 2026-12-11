package dev.mercadolab.store.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreditTransactionRequest(

        @NotNull
        @Positive
        BigDecimal credit
) {}

