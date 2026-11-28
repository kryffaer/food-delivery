package com.fooddelivery.paymentservice.domain;

import java.util.UUID;

public record PaymentMethod(UUID id, UUID customerId, String label, String provider) {
    public static PaymentMethod create(UUID customerId, String label, String provider) {
        if (label == null || label.isBlank() || label.length() > 80
                || provider == null || provider.isBlank() || provider.length() > 30) {
            throw new IllegalArgumentException("Invalid label or provider");
        }
        if (!java.util.Set.of("DEMO_CARD", "DEMO_WALLET").contains(provider)) { throw new IllegalArgumentException("Unknown demo provider"); }
        return new PaymentMethod(UUID.randomUUID(), customerId, label.strip(), provider.strip());
    }
}
