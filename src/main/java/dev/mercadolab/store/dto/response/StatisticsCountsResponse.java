package dev.mercadolab.store.dto.response;

import java.math.BigDecimal;

public record StatisticsCountsResponse(
        Long users,
        Long buyers,
        Long sellers,
        Long admins,
        Long managers,
        Long activeSellers,
        Long genericProducts,
        Long featuredProducts,
        Long specificProducts,
        BigDecimal totalSales,
        Long debitTransactions,
        BigDecimal averageSale,
        BigDecimal actualTotalCredit,
        BigDecimal historicalTotalCredit
) {}

