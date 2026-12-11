package dev.mercadolab.store.dto.response;

import java.math.BigDecimal;

public record SellerStatsResponse(
        String fullName,
        String email,
        BigDecimal totalSales,
        Long sales
) {}

