package com.learning.orderservice.client;

import com.learning.orderservice.dto.PaymentResultDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Talks to payment-service, wrapped with resilience.
 *
 * This is a REQUIRED call: if payment-service is down or its circuit is open,
 * the exception propagates so order-service can fail the order with 502.
 *
 * A DECLINED payment is a normal HTTP 200 business response (not an exception),
 * so it does NOT trip the circuit breaker -- the caller inspects the returned
 * status and rejects the order with 402 instead.
 */
@Service
public class PaymentClient {

    private static final Logger log = LoggerFactory.getLogger(PaymentClient.class);

    private final RestClient client;

    public PaymentClient(RestClient.Builder builder, @Value("${services.payment.url}") String url) {
        this.client = builder.baseUrl(url).requestFactory(Timeouts.factory()).build();
    }

    @Retry(name = "payment")
    @CircuitBreaker(name = "payment")
    public PaymentResultDto charge(Long userId, double amount) {
        PaymentResultDto result = client.post()
                .uri("/payments")
                .body(Map.of("userId", userId, "amount", amount))
                .retrieve()
                .body(PaymentResultDto.class);
        log.info("payment for user {} amount {} -> {}", userId, amount,
                result == null ? "null" : result.status());
        return result;
    }
}
