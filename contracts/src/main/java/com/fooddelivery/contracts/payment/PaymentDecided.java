package com.fooddelivery.contracts.payment;

import java.util.UUID;

public record PaymentDecided(UUID orderId, boolean approved) {
    public static final String TOPIC = "payment-decided";
}
