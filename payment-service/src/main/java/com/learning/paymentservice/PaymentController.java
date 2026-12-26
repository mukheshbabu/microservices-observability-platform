package com.learning.paymentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST API for payments. Leaf service: calls no one.
 *
 * In a real system this would talk to a payment gateway (Stripe, etc.). Here we
 * simulate the decision: any amount over a configurable threshold is DECLINED,
 * everything else is APPROVED with a generated transaction id. This is a normal
 * HTTP 200 business response either way, so order-service's circuit breaker
 * treats a decline as a success (only network/5xx failures should trip it).
 */
@RestController
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    /** Orders whose total exceeds this are declined (simulates e.g. a card limit). */
    private final double declineThreshold;

    public PaymentController(@Value("${payment.decline-threshold}") double declineThreshold) {
        this.declineThreshold = declineThreshold;
    }

    @PostMapping("/payments")
    public PaymentResponse charge(@RequestBody PaymentRequest request) {
        if (request.amount() > declineThreshold) {
            log.warn("Payment DECLINED for user {}: amount {} exceeds limit {}",
                    request.userId(), request.amount(), declineThreshold);
            return new PaymentResponse("DECLINED", null, request.amount());
        }

        String transactionId = "txn_" + UUID.randomUUID().toString().substring(0, 12);
        log.info("Payment APPROVED for user {}: amount {} (txn {})",
                request.userId(), request.amount(), transactionId);
        return new PaymentResponse("APPROVED", transactionId, request.amount());
    }
}
