package dev.mercadolab.store.controller;

import dev.mercadolab.store.dto.response.StatisticsCountsResponse;
import dev.mercadolab.store.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/counts")
    public ResponseEntity<?> counts() {
        StatisticsCountsResponse response = statisticsService.getCounts();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/sellers")
    public ResponseEntity<?> sellersStats() {
        List<?> response = statisticsService.getSellersStats();

        return ResponseEntity.ok(response);
    }
}

