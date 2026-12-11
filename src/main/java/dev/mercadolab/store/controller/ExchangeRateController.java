package dev.mercadolab.store.controller;

import dev.mercadolab.store.dto.request.ExchangeRateRequest;
import dev.mercadolab.store.dto.response.ExchangeRateResponse;
import dev.mercadolab.store.service.ExchangeRateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/exchangeRates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ExchangeRateRequest request,
                                    @AuthenticationPrincipal UserDetails user) {
        exchangeRateService.createRate(user.getUsername(), request);
        URI location = URI.create("/api/exchangeRates");

        return ResponseEntity.created(location).build();
    }

    @GetMapping
    public ResponseEntity<?> list() {
        List<?> response = exchangeRateService.getExchangeRates();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/last")
    public ResponseEntity<?> actuallyRate() {
        ExchangeRateResponse response = exchangeRateService.getLastExchangeRate();

        return ResponseEntity.ok(response);
    }
}

