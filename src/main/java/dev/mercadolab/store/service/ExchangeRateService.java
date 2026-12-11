package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.ExchangeRate;
import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.domain.repository.ExchangeRateRepository;
import dev.mercadolab.store.domain.repository.UserRepository;
import dev.mercadolab.store.dto.request.ExchangeRateRequest;
import dev.mercadolab.store.dto.response.ExchangeRateResponse;
import dev.mercadolab.store.exception.NotFoundException;
import dev.mercadolab.store.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createRate(String email, ExchangeRateRequest request) {
        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + email));

        ExchangeRate exchangeRate = ExchangeRate.builder()
                .rate(request.rate())
                .definedBy(admin)
                .timestamp(OffsetDateTime.now())
                .build();

        exchangeRateRepository.save(exchangeRate);
    }

    @Transactional(readOnly = true)
    public List<ExchangeRateResponse> getExchangeRates() {
        return exchangeRateRepository.findAll().stream()
                .map(ExchangeRateResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExchangeRateResponse getLastExchangeRate() {
        ExchangeRate exchangeRate = exchangeRateRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new NotFoundException("Not exchange rates yet"));

        return ExchangeRateResponse.fromEntity(exchangeRate);
    }
}

