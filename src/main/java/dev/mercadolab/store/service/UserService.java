package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.Transaction;
import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.domain.model.UserRole;
import dev.mercadolab.store.domain.repository.BeneficiaryRepository;
import dev.mercadolab.store.domain.repository.TransactionRepository;
import dev.mercadolab.store.domain.repository.UserRepository;
import dev.mercadolab.store.domain.specification.UserSpecifications;
import dev.mercadolab.store.dto.UserFilter;
import dev.mercadolab.store.dto.request.UserRequest;
import dev.mercadolab.store.dto.response.*;
import dev.mercadolab.store.exception.BadRequestException;
import dev.mercadolab.store.exception.ConflictException;
import dev.mercadolab.store.exception.NotFoundException;
import dev.mercadolab.store.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BeneficiaryRepository beneficiaryRepository;
    private final TransactionRepository transactionRepository;

    @Value("${credentials.default-password}")
    private String defaultPassword;

    @Transactional
    public User createUser(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered");
        }

        if (!UserRole.isValid(request.role()) || UserRole.BUYER.getValue().equals(request.role())) {
            throw new BadRequestException("Invalid role");
        }

        String activationToken = UUID.randomUUID().toString();

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(defaultPassword))
                .role(request.role())
                .ci(request.ci())
                .phoneNumber(request.phoneNumber())
                .credit(null)
                .isEnabled(request.isEnabled())
                .activationToken(activationToken)
                .timestamp(OffsetDateTime.now())
                .build();

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(String email, UserFilter filter, Pageable pageable) {
        User authenticated = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + email));

        Specification<User> spec = (root,query,cb) -> cb.conjunction();

        if (authenticated.getRole().equals(UserRole.SELLER.getValue())) {
            spec = spec.and(UserSpecifications.hasRole(UserRole.BUYER.getValue()))
                    .and(UserSpecifications.isEnabled())
                    .and(UserSpecifications.activationTokenIsNull());

            if (filter.name() != null) {
                spec = spec.and(UserSpecifications.beneficiaryCiContains(filter.name())
                                .or(UserSpecifications.nameContains(filter.name())));
            }
        } else {
            if (filter.role() != null && UserRole.isValid(filter.role())) {
                spec = spec.and(UserSpecifications.hasRole(filter.role()));
            }

            if (filter.name() != null) {
                spec = spec.and(UserSpecifications.nameContains(filter.name()));
            }
        }
        return userRepository.findAll(spec, pageable)
                .map(UserResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public UserDetailsResponse getUserDetails(Long id, String email, Pageable pageable) {
        User authenticated = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found with email: " + email));

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));

        if (authenticated.getRole().equals(UserRole.SELLER.getValue())
                && !user.getRole().equals(UserRole.BUYER.getValue())) {
            throw new ConflictException("User is not a buyer");
        }

        List<BeneficiaryResponse> beneficiaries = null;
        PageResponse<TransactionResponse> transactionHistory = null;
        if (user.getRole().equals(UserRole.BUYER.getValue())) {
            beneficiaries = beneficiaryRepository.findByBuyerId(user.getId())
                    .stream()
                    .map(BeneficiaryResponse::fromEntity)
                    .toList();

            if (authenticated.getRole().equals(UserRole.SELLER.getValue())) {
                List<TransactionResponse> lastTransactions = transactionRepository
                        .findTop5ByUserIdOrderByTimestampDesc(user.getId())
                        .stream()
                        .map(TransactionResponse::fromEntity)
                        .toList();

                transactionHistory = new PageResponse<>(new PageImpl<>(lastTransactions));
            } else {
                Page<Transaction> transactionPage = transactionRepository.findByUserId(user.getId(), pageable);

                transactionHistory = new PageResponse<>(transactionPage.map(TransactionResponse::fromEntity));
            }
        }

        return UserDetailsResponse.fromEntity(user, beneficiaries, transactionHistory);
    }

    @Transactional
    public void updateUser(Long id, UserRequest request) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));

        if (!UserRole.isValid(request.role())) {
            throw new BadRequestException("Invalid role");
        }

        if (existingUser.getRole().equals(UserRole.BUYER.getValue())
                && !request.role().equals(UserRole.BUYER.getValue())){
            throw new ConflictException("Buyer cannot change his role");
        }

        existingUser.setFirstName(request.firstName());
        existingUser.setLastName(request.lastName());
        existingUser.setEmail(request.email());
        existingUser.setRole(request.role());
        existingUser.setIsEnabled(request.isEnabled());
        existingUser.setCi(request.ci());
        existingUser.setPhoneNumber(request.phoneNumber());

        userRepository.save(existingUser);
    }

    @Transactional(readOnly = true)
    public List<SellerResponse> getSellers() {
        return userRepository.findByRole(UserRole.SELLER.getValue()).stream()
                .map(SellerResponse::fromEntity)
                .toList();
    }

    @Transactional
    public void switchUser(Long id, Boolean isEnabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User no found with id: " + id));

        user.setIsEnabled(isEnabled);
        userRepository.save(user);
    }
}

