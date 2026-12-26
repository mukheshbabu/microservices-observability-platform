package com.learning.paymentservice;

/**
 * The result of a payment attempt.
 *
 * status is "APPROVED" or "DECLINED". A declined payment is a normal business
 * outcome (HTTP 200), not an error -- so callers using a circuit breaker do NOT
 * count it as a failure. transactionId is present only when approved.
 */
public record PaymentResponse(String status, String transactionId, double amount) {
}
