package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.Beneficiary;
import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.domain.repository.BeneficiaryRepository;
import dev.mercadolab.store.domain.repository.UserRepository;
import dev.mercadolab.store.dto.request.BeneficiaryRequest;
import dev.mercadolab.store.dto.response.BeneficiaryResponse;
import dev.mercadolab.store.exception.NotFoundException;
import dev.mercadolab.store.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addBeneficiary(String user, BeneficiaryRequest request) {
        User buyer = userRepository.findByEmail(user)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + user));

        Beneficiary beneficiary = Beneficiary.builder()
                .buyer(buyer)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .ci(request.ci())
                .isActive(true)
                .timestamp(OffsetDateTime.now())
                .build();

        beneficiaryRepository.save(beneficiary);
    }

    @Transactional
    public void switchBeneficiary(String user, Long id, Boolean isActivate) {
        User buyer = userRepository.findByEmail(user)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + user));

        Beneficiary beneficiary = beneficiaryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Beneficiary not found with id: " + id));

        if (!beneficiary.getBuyerId().equals(buyer.getId())){
            throw new UnauthorizedException("This beneficiary don't belong to this user");
        }

        beneficiary.setIsActive(isActivate);
        beneficiaryRepository.save(beneficiary);
    }

    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getBeneficiaries(String user) {
        User buyer = userRepository.findByEmail(user)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + user));

        return beneficiaryRepository.findByBuyerId(buyer.getId())
                .stream()
                .map(BeneficiaryResponse::fromEntity)
                .toList();
    }

    @Transactional
    public void updateBeneficiary(String user, Long id, BeneficiaryRequest beneficiaryRequest) {
        User buyer = userRepository.findByEmail(user)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + user));

        Beneficiary beneficiary = beneficiaryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Beneficiary not found with id: " + id));

        if (!beneficiary.getBuyerId().equals(buyer.getId())){
            throw new UnauthorizedException("This beneficiary don't belong to this user");
        }

        beneficiary.setFirstName(beneficiaryRequest.firstName());
        beneficiary.setLastName(beneficiaryRequest.lastName());
        beneficiary.setCi(beneficiaryRequest.ci());

        beneficiaryRepository.save(beneficiary);
    }

}

