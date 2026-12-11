package dev.mercadolab.store.domain.repository;

import dev.mercadolab.store.domain.model.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {
    Optional<ExchangeRate> findTopByOrderByIdDesc();
}

