package com.learning.orderservice;

/**
 * The JSON body a client POSTs to /orders, e.g.:
 *   { "userId": 1, "productId": 2, "quantity": 3 }
 */
public record CreateOrderRequest(Long userId, Long productId, int quantity) {
}
