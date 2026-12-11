package dev.mercadolab.store.domain.repository;


import dev.mercadolab.store.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByEmail(String email);
    Optional<User> findByActivationToken(String token);
    boolean existsByEmail(String email);

    @Query("SELECT u.role, COUNT(u) FROM User u GROUP BY u.role")
    List<Object[]> countUsersByRole();

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'seller' AND u.isEnabled = true")
    Long countSellersByIsEnabledTrue();

    @Query("SELECT SUM(u.credit) FROM User u WHERE u.role = 'buyer'")
    Optional<BigDecimal> sumCreditByBuyer();

    @Query("SELECT u From User u WHERE u.role = :role")
    List<User> findByRole(@Param("role") String role);
}

