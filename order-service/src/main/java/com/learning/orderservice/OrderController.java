package com.learning.orderservice;

import com.learning.orderservice.client.NotificationClient;
import com.learning.orderservice.client.PaymentClient;
import com.learning.orderservice.client.ProductClient;
import com.learning.orderservice.client.UserClient;
import com.learning.orderservice.dto.PaymentResultDto;
import com.learning.orderservice.dto.ProductDto;
import com.learning.orderservice.dto.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * REST API for orders — the aggregator that calls user, product and notification.
 *
 * The actual HTTP calls now live in resilient client beans (UserClient, etc.)
 * wrapped with retry + circuit breaker. This controller focuses on the business
 * flow and turning outcomes into the right HTTP status:
 *   - dependency says "not found" (empty) -> 400 Bad Request
 *   - payment declined                    -> 402 Payment Required
 *   - dependency down / circuit open      -> 502 Bad Gateway
 */
@RestController
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final UserClient userClient;
    private final ProductClient productClient;
    private final NotificationClient notificationClient;
    private final PaymentClient paymentClient;

    private final Map<Long, Order> orders = new LinkedHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public OrderController(UserClient userClient, ProductClient productClient,
                           NotificationClient notificationClient, PaymentClient paymentClient) {
        this.userClient = userClient;
        this.productClient = productClient;
        this.notificationClient = notificationClient;
        this.paymentClient = paymentClient;
    }

    @GetMapping("/orders")
    public Collection<Order> getAllOrders() {
        return orders.values();
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        Order order = orders.get(id);
        return order == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(order);
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request) {
        log.info("Creating order: userId={} productId={} quantity={}",
                request.userId(), request.productId(), request.quantity());

        // ---- Step 1: verify the user ----
        Optional<UserDto> userOpt;
        try {
            userOpt = userClient.getUser(request.userId());
        } catch (Exception e) {   // ResourceAccessException (down/timeout) or CallNotPermittedException (circuit open)
            log.error("user-service unavailable: {}", e.toString());
            return dependencyDown("user-service");
        }
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "user not found", "userId", request.userId()));
        }
        UserDto user = userOpt.get();

        // ---- Step 2: fetch the product + price ----
        Optional<ProductDto> productOpt;
        try {
            productOpt = productClient.getProduct(request.productId());
        } catch (Exception e) {
            log.error("product-service unavailable: {}", e.toString());
            return dependencyDown("product-service");
        }
        if (productOpt.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "product not found", "productId", request.productId()));
        }
        ProductDto product = productOpt.get();
        double total = product.price() * request.quantity();

        // ---- Step 3: charge payment (REQUIRED) ----
        PaymentResultDto payment;
        try {
            payment = paymentClient.charge(user.id(), total);
        } catch (Exception e) {   // ResourceAccessException (down/timeout) or CallNotPermittedException (circuit open)
            log.error("payment-service unavailable: {}", e.toString());
            return dependencyDown("payment-service");
        }
        if (payment == null || !payment.approved()) {
            log.warn("Payment declined for {} (amount {})", user.name(), total);
            return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)   // HTTP 402
                    .body(Map.of("error", "payment declined", "amount", String.valueOf(total)));
        }

        // ---- Step 4: build + store the order ----
        long id = idSequence.incrementAndGet();
        Order order = new Order(
                id,
                user.id(), user.name(),
                product.id(), product.name(),
                request.quantity(), total,
                payment.transactionId());
        orders.put(id, order);
        log.info("Order #{} created for {} ({} x {} = {}, txn {})",
                id, user.name(), request.quantity(), product.name(), total, payment.transactionId());

        // ---- Step 5: best-effort confirmation (never fails the order) ----
        notificationClient.send(user.email(),
                "Your order #" + id + " for " + product.name() + " is confirmed.");

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    private ResponseEntity<Map<String, String>> dependencyDown(String service) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)   // HTTP 502
                .body(Map.of("error", "dependency unavailable", "service", service));
    }
}
