package com.fooddelivery.identityservice.domain.model;

import java.util.UUID;

public record DeliveryAddress(UUID id, UUID customerId, String label, String address) {
    public static DeliveryAddress create(UUID customerId, String label, String address) {
        if (label == null || label.isBlank() || label.length() > 80
                || address == null || address.isBlank() || address.length() > 255) {
            throw new IllegalArgumentException("Invalid label or address");
        }

        return new DeliveryAddress(UUID.randomUUID(), customerId, label.strip(), address.strip());
    }
}
