package com.learning.orderservice.dto;

/**
 * A local copy of the shape returned by payment-service's POST /payments.
 *
 * status is "APPROVED" or "DECLINED"; transactionId is present only when approved.
 */
public record PaymentResultDto(String status, String transactionId, double amount) {

    public boolean approved() {
        return "APPROVED".equals(status);
    }
}
