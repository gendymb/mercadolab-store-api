package dev.mercadolab.store.controller;

import dev.mercadolab.store.dto.request.BeneficiaryRequest;
import dev.mercadolab.store.exception.BadRequestException;
import dev.mercadolab.store.service.BeneficiaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @PostMapping
    public ResponseEntity<?> addBeneficiary(@AuthenticationPrincipal UserDetails userDetails,
                                            @Valid @RequestBody BeneficiaryRequest beneficiaryRequest) {
        beneficiaryService.addBeneficiary(userDetails.getUsername(), beneficiaryRequest);
        URI location = URI.create("/api/beneficiaries");

        return ResponseEntity.created(location).build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> switchBeneficiary(@PathVariable Long id, @RequestBody Map<String, Boolean> request,
                                               @AuthenticationPrincipal UserDetails user) {
        Boolean isActivate = request.get("isActivate");
        if (isActivate != null) {
            beneficiaryService.switchBeneficiary(user.getUsername(), id, isActivate);
        } else {
            throw new BadRequestException("Invalid body");
        }

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<?> getBeneficiaries(@AuthenticationPrincipal UserDetails userDetails) {
        List<?> response = beneficiaryService.getBeneficiaries(userDetails.getUsername());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateBeneficiary(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails,
                                               @Valid @RequestBody BeneficiaryRequest request) {
        beneficiaryService.updateBeneficiary(userDetails.getUsername(), id, request);

        return ResponseEntity.noContent().build();
    }

}

