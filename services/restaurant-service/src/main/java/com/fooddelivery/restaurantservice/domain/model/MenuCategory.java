package com.fooddelivery.restaurantservice.domain.model;

import java.util.UUID;

public record MenuCategory(UUID id, UUID restaurantId, String name) {
    public static MenuCategory create(UUID restaurantId, String name) {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Invalid category name");
        }
        return new MenuCategory(UUID.randomUUID(), restaurantId, name.strip());
    }
}
