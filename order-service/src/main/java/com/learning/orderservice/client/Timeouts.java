package com.learning.orderservice.client;

import org.springframework.boot.web.client.ClientHttpRequestFactories;
import org.springframework.boot.web.client.ClientHttpRequestFactorySettings;
import org.springframework.http.client.ClientHttpRequestFactory;

import java.time.Duration;

/**
 * Builds an HTTP request factory with short connect/read timeouts.
 *
 * Why: without a timeout, calling a hung dependency makes order-service hang too
 * (threads pile up -> the whole service can fall over). A 2s timeout means a
 * slow/dead dependency fails FAST, which then feeds the retry + circuit breaker.
 */
public final class Timeouts {

    private Timeouts() {}

    public static ClientHttpRequestFactory factory() {
        ClientHttpRequestFactorySettings settings = ClientHttpRequestFactorySettings.DEFAULTS
                .withConnectTimeout(Duration.ofSeconds(2))
                .withReadTimeout(Duration.ofSeconds(2));
        return ClientHttpRequestFactories.get(settings);
    }
}
