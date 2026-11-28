package com.fooddelivery.contracts.payment;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequested(UUID orderId, UUID customerId, BigDecimal amount) {
    public static final String TOPIC = "payment-requested";
}
