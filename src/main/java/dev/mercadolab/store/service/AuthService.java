package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.Transaction;
import dev.mercadolab.store.domain.model.TransactionType;
import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.domain.model.UserRole;
import dev.mercadolab.store.domain.repository.BeneficiaryRepository;
import dev.mercadolab.store.domain.repository.TransactionRepository;
import dev.mercadolab.store.domain.repository.UserRepository;
import dev.mercadolab.store.dto.request.*;
import dev.mercadolab.store.dto.response.AuthBuyerResponse;
import dev.mercadolab.store.dto.response.AuthUserResponse;
import dev.mercadolab.store.dto.response.AuthResponse;
import dev.mercadolab.store.dto.response.TransactionResponse;
import dev.mercadolab.store.exception.*;
import dev.mercadolab.store.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public AuthResponse authenticateUser(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + request.email()));

        if (user.getActivationToken() != null) {
            throw new UnauthorizedException("User is not active");
        } else if (!user.getIsEnabled()) {
            throw new UnauthorizedException("User is not enabled");
        } else if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadRequestException("User password is incorrect");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email());
        String jwtToken = jwtService.generateToken(userDetails);
        BigDecimal credit = user.getRole().equals(UserRole.BUYER.getValue()) ? user.getCredit() : null;

        return new AuthResponse(user.getFirstName(),user.getRole(),jwtToken,credit);
    }

    @Transactional
    public User registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered");
        }

        String activationToken = UUID.randomUUID().toString();

        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(UserRole.BUYER.getValue())
                .ci(null)
                .phoneNumber(request.phoneNumber())
                .credit(BigDecimal.ZERO)
                .isEnabled(true)
                .activationToken(activationToken)
                .timestamp(OffsetDateTime.now())
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public void activateUser(String token) {
        User user = userRepository.findByActivationToken(token)
                .orElseThrow(() -> new ConflictException("Invalid activation token"));

        user.setActivationToken(null);
        userRepository.save(user);
    }

    @Transactional
    public void registerUserPassword(RegisterPasswordRequest request) {
        User user = userRepository.findByActivationToken(request.token())
                .orElseThrow(() -> new ConflictException("Invalid activation token"));


        if (!user.getIsEnabled()) {
            throw new UnauthorizedException("User is not enabled");
        } else if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BadRequestException("Incorrect current password");
        }

        user.setActivationToken(null);
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public void setUserPassword(SetPasswordRequest request, String authUser) {
        User user;
        if (authUser != null) {
            user = userRepository.findByEmail(authUser)
                    .orElseThrow(() -> new NotFoundException("Authenticated user not found with email: " + authUser));
        } else if (request.token() != null) {
            user = userRepository.findByActivationToken(request.token())
                    .orElseThrow(() -> new ConflictException("Invalid activation token"));

            if (!user.getIsEnabled()) {
                throw new UnauthorizedException("User is not enabled");
            }
        } else {
            throw new BadRequestException("Bad Request");
        }

         if (!(passwordEncoder.matches(request.oldPassword(), user.getPassword())
                && request.newPassword().equals(request.confirmPassword()))) {
            throw new BadRequestException("Incorrect current passwords");
        }

        user.setActivationToken(null);
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    @Transactional
    public User resetUserPassword(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));

        if (user.getActivationToken() != null) {
            throw new UnauthorizedException("User is not activated");
        } else if (!user.getIsEnabled()) {
            throw new UnauthorizedException("User is not enabled");
        }

        String activationToken = UUID.randomUUID().toString();
        user.setActivationToken(activationToken);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Object getAuthUser(String email) {
        User authenticated = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Authenticated user not found with email: " + email));

        if (authenticated.getRole().equals(UserRole.BUYER.getValue())) {
            return getAuthBuyerUser(authenticated);
        } else {
            return AuthUserResponse.fromEntity(authenticated);
        }
    }

    private AuthBuyerResponse getAuthBuyerUser(User buyer) {

        BigDecimal totalDebit = transactionRepository
                .sumAmountsByUserIdAndType(TransactionType.DEBIT.getValue(), buyer.getId())
                .orElse(BigDecimal.ZERO);

        BigDecimal totalCredit = transactionRepository
                .sumAmountsByUserIdAndType(TransactionType.CREDIT.getValue(), buyer.getId())
                .orElse(BigDecimal.ZERO);

        Long activeBeneficiaries = beneficiaryRepository.countByBuyerIdAndIsActiveTrue(buyer.getId());

        YearMonth currentMonth = YearMonth.now();
        OffsetDateTime start = currentMonth.atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime end = currentMonth.atEndOfMonth().atTime(23, 59, 59).atOffset(ZoneOffset.UTC);

        Long monthTransactions = transactionRepository.countByUserIdAndTimestampBetween(buyer.getId(), start, end);

        List<Transaction> lastTransactions = transactionRepository.findTop5ByUserIdOrderByTimestampDesc(buyer.getId());
        List<TransactionResponse> transactionHistory = lastTransactions.stream()
                .map(TransactionResponse::fromEntity)
                .toList();

        return AuthBuyerResponse.fromEntity(buyer, totalDebit, totalCredit, activeBeneficiaries, monthTransactions,
                                            transactionHistory);
    }

    @Transactional
    public void updateAuthUser(String email, AuthUserRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Authenticated user not found with email: " + email));

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setCi(request.ci());
        user.setPhoneNumber(request.phoneNumber());

        userRepository.save(user);
    }
}

