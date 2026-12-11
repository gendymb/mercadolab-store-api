package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.TransactionType;
import dev.mercadolab.store.domain.model.UserRole;
import dev.mercadolab.store.domain.repository.GenericProductRepository;
import dev.mercadolab.store.domain.repository.ProductRepository;
import dev.mercadolab.store.domain.repository.TransactionRepository;
import dev.mercadolab.store.domain.repository.UserRepository;
import dev.mercadolab.store.dto.response.SellerStatsResponse;
import dev.mercadolab.store.dto.response.StatisticsCountsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final UserRepository userRepository;
    private final GenericProductRepository genericProductRepository;
    private final TransactionRepository transactionRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public StatisticsCountsResponse getCounts() {
        Map<String, Long> userCountsByRole = getUserCountsByRole();
        Long totalUsers = userCountsByRole.values().stream()
                .mapToLong(Long::longValue)
                .sum();

        Long buyers = userCountsByRole.getOrDefault(UserRole.BUYER.getValue(), 0L);
        Long sellers = userCountsByRole.getOrDefault(UserRole.SELLER.getValue(), 0L);
        Long admins = userCountsByRole.getOrDefault(UserRole.ADMIN.getValue(), 0L);
        Long managers = userCountsByRole.getOrDefault(UserRole.MANAGER.getValue(), 0L);

        Long activeSellers = userRepository.countSellersByIsEnabledTrue();

        Long genericProducts = genericProductRepository.count();
        Long featuredProducts = genericProductRepository.countByIsFeaturedTrue();
        Long specificProducts = productRepository.count();

        BigDecimal totalSales = transactionRepository.sumAmountsByType(TransactionType.DEBIT.getValue())
                .orElse(BigDecimal.ZERO);
        Long debitTransactions = transactionRepository.countByTransactionType(TransactionType.DEBIT.getValue());

        BigDecimal averageSale = BigDecimal.ZERO;
        if (debitTransactions != null && debitTransactions > 0) {
            averageSale = totalSales.divide(BigDecimal.valueOf(debitTransactions),2,RoundingMode.HALF_UP);
        }

        BigDecimal actualTotalCredit = userRepository.sumCreditByBuyer().orElse(BigDecimal.ZERO);
        BigDecimal historicalTotalCredit = transactionRepository.sumAmountsByType(TransactionType.CREDIT.getValue()).
                orElse(BigDecimal.ZERO);

        return new StatisticsCountsResponse(
                totalUsers, buyers, sellers, admins, managers, activeSellers,
                genericProducts, featuredProducts,
                specificProducts,
                totalSales, debitTransactions, averageSale,
                actualTotalCredit, historicalTotalCredit
        );
    }

    public List<SellerStatsResponse> getSellersStats() {
        return transactionRepository.getSellersStats();
    }

    private Map<String, Long> getUserCountsByRole() {
        List<Object[]> results = userRepository.countUsersByRole();
        Map<String, Long> counts = new HashMap<>();
        for (Object[] result : results) {
            String role = (String) result[0];
            Long count = ((Number) result[1]).longValue();
            counts.put(role, count);
        }
        return counts;
    }
}

