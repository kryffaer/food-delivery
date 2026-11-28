package com.fooddelivery.orderservice.domain.model;

import java.util.UUID;

public record OrderLine(UUID itemId, int quantity) {
    public OrderLine {
        if (itemId == null || quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("Invalid order line");
        }
    }
}
