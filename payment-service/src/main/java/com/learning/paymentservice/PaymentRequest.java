package com.learning.paymentservice;

/**
 * The JSON body a caller POSTs to /payments, e.g.:
 *   { "userId": 1, "amount": 74.97 }
 */
public record PaymentRequest(Long userId, double amount) {
}
