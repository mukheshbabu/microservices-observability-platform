package com.learning.orderservice.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Talks to notification-service.
 *
 * This call is BEST-EFFORT: if it fails, the order still succeeded, so the
 * circuit-breaker fallback just logs a warning instead of failing the request.
 */
@Service
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestClient client;

    public NotificationClient(RestClient.Builder builder, @Value("${services.notification.url}") String url) {
        this.client = builder.baseUrl(url).requestFactory(Timeouts.factory()).build();
    }

    @CircuitBreaker(name = "notification", fallbackMethod = "sendFallback")
    public void send(String to, String message) {
        client.post()
                .uri("/notify")
                .body(Map.of("to", to, "message", message))
                .retrieve()
                .toBodilessEntity();
        log.info("notification sent to {}", to);
    }

    /** Called when notification-service is down or its circuit is open. */
    @SuppressWarnings("unused")
    public void sendFallback(String to, String message, Throwable t) {
        log.warn("notification to {} skipped (notification-service unavailable): {}", to, t.toString());
    }
}
