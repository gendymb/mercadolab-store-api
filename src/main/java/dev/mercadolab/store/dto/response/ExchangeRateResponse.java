package dev.mercadolab.store.dto.response;

import dev.mercadolab.store.domain.model.ExchangeRate;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ExchangeRateResponse(
        Long id,
        BigDecimal rate,
        String userId,
        OffsetDateTime timestamp
) {
    public static ExchangeRateResponse fromEntity(ExchangeRate exchangeRate) {
        return new ExchangeRateResponse(
                exchangeRate.getId(),
                exchangeRate.getRate(),
                exchangeRate.getDefinedBy().getFullName(),
                exchangeRate.getTimestamp()
        );
    }
}

