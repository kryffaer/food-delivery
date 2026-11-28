package com.fooddelivery.paymentservice.domain;

import java.math.BigDecimal;
import java.util.UUID;

public record Payment(UUID orderId, UUID customerId, BigDecimal amount, boolean approved) {
    private static final BigDecimal DEMO_LIMIT = new BigDecimal("5000.00");

    public static Payment authorize(UUID orderId, UUID customerId, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        return new Payment(orderId, customerId, amount, amount.compareTo(DEMO_LIMIT) <= 0);
    }
}
