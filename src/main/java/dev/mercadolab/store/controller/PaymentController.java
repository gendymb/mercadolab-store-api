package dev.mercadolab.store.controller;

import dev.mercadolab.store.domain.model.Transaction;
import dev.mercadolab.store.dto.request.CreditTransactionRequest;
import dev.mercadolab.store.service.EmailService;
import dev.mercadolab.store.service.StripePaymentService;
import dev.mercadolab.store.service.TransactionService;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    private final StripePaymentService stripePaymentService;
    private final TransactionService transactionService;
    private final EmailService emailService;

    @PostMapping("/checkout")
    public ResponseEntity<?> createCheckoutSession(@AuthenticationPrincipal UserDetails user,
                                                   @Valid @RequestBody CreditTransactionRequest request) {
        try {
            Session session = stripePaymentService.createCheckoutSession(user.getUsername(), request);
            return ResponseEntity.ok(Map.of("checkoutUrl", session.getUrl()));

        } catch (StripeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<?> handleWebhook(@RequestBody String payload,
                                           @RequestHeader("Stripe-Signature") String sigHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid Signature"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Unexpected error"));
        }

        if ("checkout.session.completed".equals(event.getType())) {
            EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();

            if (dataObjectDeserializer.getObject().isPresent()) {
                Session session = (Session) dataObjectDeserializer.getObject().get();

                Map<String, String> metadata = session.getMetadata();
                if (metadata != null) {
                    String email = metadata.get("userEmail");
                    BigDecimal credit = new BigDecimal(metadata.get("creditAmount"));
                    String stripeId = session.getId();

                    Transaction transaction = transactionService.createCreditTransaction(email, credit, stripeId);
                    if (transaction != null) {
                        emailService.sendCreditTransactionNotification(transaction);
                    }
                } else {
                    log.warn("Empty metadata in session: {}", session.getId());
                }
            } else {
                log.warn("Webhook event data could not be deserialized. Raw payload: {}", event);
            }
        } else {
            log.warn("Stripe event failed: {}", event.getType());

        }

        return ResponseEntity.ok().build();
    }
}


