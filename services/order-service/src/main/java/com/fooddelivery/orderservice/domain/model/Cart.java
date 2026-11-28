package com.fooddelivery.orderservice.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record Cart(UUID customerId, UUID restaurantId, List<OrderLine> lines) {
    public Cart {
        Objects.requireNonNull(customerId);
        Objects.requireNonNull(restaurantId);
        Order.validateLines(lines);
        lines = List.copyOf(lines);
    }
}
