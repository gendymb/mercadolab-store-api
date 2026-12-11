package dev.mercadolab.store.domain.repository;

import dev.mercadolab.store.domain.model.Transaction;
import dev.mercadolab.store.dto.response.SellerStatsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
    @Query("SELECT t FROM Transaction t WHERE t.user.id = :userId")
    Page<Transaction> findByUserId(@Param("userId") Long userId, Pageable pageable);

    List<Transaction> findTop5ByUserIdOrderByTimestampDesc(Long userId);
    boolean existsByPaymentIntentId(String paymentIntentId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE LOWER(t.transactionType) = :type")
    Optional<BigDecimal> sumAmountsByType(@Param("type") String type);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE LOWER(t.transactionType) = :type AND t.user.id = :userId")
    Optional<BigDecimal> sumAmountsByUserIdAndType(@Param("type") String type, @Param("userId") Long userId);

    @Query("SELECT COUNT(t.id) FROM Transaction t WHERE LOWER(t.transactionType) = :type")
    Long countByTransactionType(@Param("type") String type);

    Long countByUserIdAndTimestampBetween(Long userId, OffsetDateTime start, OffsetDateTime end);

    @Query("""
        SELECT new dev.mercadolab.store.dto.response.SellerStatsResponse(
            CONCAT(seller.firstName, ' ', seller.lastName),
            seller.email,
            COALESCE(SUM(t.amount), 0),
            COUNT(t)
        )
        FROM Transaction t
        JOIN t.seller seller
        WHERE t.transactionType = 'debit'
        GROUP BY seller.id, seller.firstName, seller.lastName, seller.email
        ORDER BY SUM(t.amount) DESC
        """)
    List<SellerStatsResponse> getSellersStats();
}

