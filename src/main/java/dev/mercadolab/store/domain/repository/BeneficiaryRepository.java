package dev.mercadolab.store.domain.repository;

import dev.mercadolab.store.domain.model.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findByBuyerId(Long buyerId);

    Long countByBuyerIdAndIsActiveTrue(Long buyerId);
}

