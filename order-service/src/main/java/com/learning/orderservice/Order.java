package com.learning.orderservice;

/**
 * A completed order. Notice it stores the user's name and product name/price
 * that we fetched from the other services at order time — so the order is
 * self-contained even if those services change later.
 */
public record Order(
        Long id,
        Long userId,
        String userName,
        Long productId,
        String productName,
        int quantity,
        double total,
        String transactionId
) {
}
