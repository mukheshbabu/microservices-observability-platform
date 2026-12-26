package com.learning.orderservice.client;

import com.learning.orderservice.dto.UserDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/**
 * Talks to user-service, wrapped with resilience.
 *
 * @Retry          -> retry transient failures a few times (see application.properties)
 * @CircuitBreaker -> if failures pile up, "open" the circuit and fail fast for a while
 *
 * The RestClient is built from the injected RestClient.Builder (which carries the
 * tracing instrumentation, so traceId propagates) plus our short timeouts.
 */
@Service
public class UserClient {

    private static final Logger log = LoggerFactory.getLogger(UserClient.class);

    private final RestClient client;

    public UserClient(RestClient.Builder builder, @Value("${services.user.url}") String url) {
        this.client = builder.baseUrl(url).requestFactory(Timeouts.factory()).build();
    }

    @Retry(name = "user")
    @CircuitBreaker(name = "user")
    public Optional<UserDto> getUser(Long id) {
        try {
            UserDto user = client.get().uri("/users/{id}", id).retrieve().body(UserDto.class);
            return Optional.ofNullable(user);
        } catch (HttpClientErrorException.NotFound e) {
            // 404 is a valid business answer ("no such user"), NOT a failure.
            // Returning empty means the circuit breaker records this call as a success.
            log.info("user {} not found", id);
            return Optional.empty();
        }
    }
}
