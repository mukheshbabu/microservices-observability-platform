package com.learning.orderservice.client;

import com.learning.orderservice.dto.ProductDto;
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
 * Talks to product-service, wrapped with retry + circuit breaker.
 */
@Service
public class ProductClient {

    private static final Logger log = LoggerFactory.getLogger(ProductClient.class);

    private final RestClient client;

    public ProductClient(RestClient.Builder builder, @Value("${services.product.url}") String url) {
        this.client = builder.baseUrl(url).requestFactory(Timeouts.factory()).build();
    }

    @Retry(name = "product")
    @CircuitBreaker(name = "product")
    public Optional<ProductDto> getProduct(Long id) {
        try {
            ProductDto product = client.get().uri("/products/{id}", id).retrieve().body(ProductDto.class);
            return Optional.ofNullable(product);
        } catch (HttpClientErrorException.NotFound e) {
            log.info("product {} not found", id);
            return Optional.empty();
        }
    }
}
