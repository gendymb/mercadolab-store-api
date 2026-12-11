package dev.mercadolab.store.service;

import dev.mercadolab.store.domain.model.User;
import dev.mercadolab.store.domain.repository.UserRepository;
import dev.mercadolab.store.dto.request.CreditTransactionRequest;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class StripePaymentService {

    @Value("${app.frontend.stripe.success-url}")
    private String successUrl;
    @Value("${app.frontend.stripe.cancel-url}")
    private String cancelUrl;

    private final UserRepository userRepository;

    public Session createCheckoutSession(String email, CreditTransactionRequest request) throws StripeException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(successUrl)
                .setCancelUrl(cancelUrl)
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("usd")
                                .setUnitAmount(request.credit().multiply(BigDecimal.valueOf(100)).longValue())
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("Recarga de crédito")
                                        .build())
                                .build())
                        .build())

                .putMetadata("userEmail", user.getEmail())
                .putMetadata("creditAmount", request.credit().toPlainString())
                .build();

        return Session.create(params);
    }
}


