package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.*;
import dev.mercadolab.store.domain.repository.BeneficiaryRepository;
import dev.mercadolab.store.domain.repository.ExchangeRateRepository;
import dev.mercadolab.store.domain.repository.TransactionRepository;
import dev.mercadolab.store.domain.repository.UserRepository;
import dev.mercadolab.store.domain.specification.TransactionSpecifications;
import dev.mercadolab.store.dto.TransactionFilter;
import dev.mercadolab.store.dto.request.DebitTransactionRequest;
import dev.mercadolab.store.dto.request.RefundTransactionRequest;
import dev.mercadolab.store.dto.response.TransactionResponse;
import dev.mercadolab.store.exception.BadRequestException;
import dev.mercadolab.store.exception.ConflictException;
import dev.mercadolab.store.exception.NotFoundException;
import dev.mercadolab.store.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    @Transactional
    public Transaction createDebitTransaction(String email, DebitTransactionRequest request) {
        User seller = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + email));

        User buyer = userRepository.findById(request.buyerId())
                .orElseThrow(() -> new NotFoundException("Buyer not found with id: " + request.buyerId()));

        Beneficiary beneficiary = beneficiaryRepository.findById(request.beneficiaryId())
                .orElseThrow(() -> new NotFoundException("Beneficiary not found with id: " + request.beneficiaryId()));

        if (!buyer.getBeneficiaries().contains(beneficiary)) {
            throw new ConflictException("This beneficiary don't belong to this user");
        }

        ExchangeRate lastRate = exchangeRateRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new NotFoundException("Not exchange rate yet"));
        BigDecimal rate = lastRate.getRate();
        BigDecimal amountInUsd = request.amount().divide(rate, 2, RoundingMode.HALF_UP);

        if (buyer.getCredit().compareTo(amountInUsd) < 0) {
            throw new BadRequestException("Insufficient funds. Buyer has: " + buyer.getCredit() + " USD");
        }

        buyer.setCredit(buyer.getCredit().subtract(amountInUsd));
        userRepository.save(buyer);

        Transaction transaction = Transaction.builder()
                .seller(seller)
                .user(buyer)
                .beneficiary(beneficiary)
                .transactionType(TransactionType.DEBIT.getValue())
                .amount(amountInUsd)
                .description(request.description())
                .timestamp(OffsetDateTime.now())
                .build();

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction createCreditTransaction(String email, BigDecimal credit, String paymentIntentId) {
        if (transactionRepository.existsByPaymentIntentId(paymentIntentId)) {
            return null;
        }

        User buyer = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + email));

        buyer.setCredit(buyer.getCredit().add(credit));
        userRepository.save(buyer);

        Transaction transaction = Transaction.builder()
                .seller(null)
                .user(buyer)
                .beneficiary(null)
                .transactionType(TransactionType.CREDIT.getValue())
                .amount(credit)
                .description(null)
                .timestamp(OffsetDateTime.now())
                .paymentIntentId(paymentIntentId)
                .build();

        return transactionRepository.save(transaction);
    }

    @Transactional
    public Transaction createRefundTransaction(String email, RefundTransactionRequest request) {
        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated admin not found with email: " + email));

        User buyer = userRepository.findById(request.buyerId())
                .orElseThrow(() -> new NotFoundException("Buyer not found with id: " + request.buyerId()));

        buyer.setCredit(buyer.getCredit().add(request.amount()));
        userRepository.save(buyer);

        Transaction transaction = Transaction.builder()
                .seller(admin)
                .user(buyer)
                .beneficiary(null)
                .transactionType(TransactionType.REFUND.getValue())
                .amount(request.amount())
                .description(request.description())
                .timestamp(OffsetDateTime.now())
                .build();

        return transactionRepository.save(transaction);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactions(String email, TransactionFilter filter, Pageable pageable) {
        Specification<Transaction> spec = (root, query, cb) -> cb.conjunction();

        User buyer = email != null
                ? userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email))
                : null;

        if (buyer != null) {
            spec = spec.and(TransactionSpecifications.toBuyer(buyer));
        }

        if (filter != null && !filter.isEmpty()) {
            if (filter.type() != null && TransactionType.isValid(filter.type())) {
                spec = spec.and(TransactionSpecifications.typeOf(filter.type()));
            }

            if (filter.sellerId() != null && buyer == null) {
                User seller = userRepository.findById(filter.sellerId())
                        .orElseThrow(() -> new NotFoundException("Seller not found with id: " + filter.sellerId()));

                spec = spec.and(TransactionSpecifications.bySeller(seller));
            }

            if (filter.dates() != null && !filter.dates().isEmpty()) {
                spec = spec.and(TransactionSpecifications.betweenDates(filter.dates()));
            }
        }

        return transactionRepository.findAll(spec, pageable)
                .map(TransactionResponse::fromEntity);
    }
}

