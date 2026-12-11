package dev.mercadolab.store.controller;

import dev.mercadolab.store.domain.model.Transaction;
import dev.mercadolab.store.dto.TransactionFilter;
import dev.mercadolab.store.dto.request.DebitTransactionRequest;
import dev.mercadolab.store.dto.request.RefundTransactionRequest;
import dev.mercadolab.store.dto.response.PageResponse;
import dev.mercadolab.store.service.EmailService;
import dev.mercadolab.store.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final EmailService emailService;

    @PostMapping("/debit")
    public ResponseEntity<?> debit(@Valid @RequestBody DebitTransactionRequest request,
                                   @AuthenticationPrincipal UserDetails user) {
        Transaction transaction = transactionService.createDebitTransaction(user.getUsername(), request);
        URI location = URI.create("/api/transactions?type=debit");
        emailService.sendDebitTransactionNotification(transaction);

        return ResponseEntity.created(location).build();
    }

    @PostMapping("/refund")
    public ResponseEntity<?> refund(@Valid @RequestBody RefundTransactionRequest request,
                                    @AuthenticationPrincipal UserDetails user) {
        Transaction transaction = transactionService.createRefundTransaction(user.getUsername(), request);
        URI location = URI.create("/api/transactions?type=refund");
        emailService.sendRefundNotification(transaction);

        return ResponseEntity.created(location).build();
    }

    @GetMapping()
    public ResponseEntity<?> list(@ModelAttribute TransactionFilter filter,
                                  @PageableDefault(size = 10, sort = "id",
                                          direction = Sort.Direction.DESC) Pageable pageable) {
        Page<?> response = transactionService.getTransactions(null, filter, pageable);

        return ResponseEntity.ok(new PageResponse<>(response));
    }

    @GetMapping("/buyer")
    public ResponseEntity<?> listByBuyer(@ModelAttribute TransactionFilter filter,
                                         @AuthenticationPrincipal UserDetails user,
                                         @PageableDefault(size = 10,
                                                 sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<?> response = transactionService.getTransactions(user.getUsername(), filter, pageable);

        return ResponseEntity.ok(new PageResponse<>(response));
    }
}

