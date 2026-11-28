package com.fooddelivery.restaurantservice.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public class MenuItem {
    private UUID id;
    private UUID restaurantId;
    private UUID categoryId;
    private String name;
    private BigDecimal price;
    private boolean isAvailable;

    public MenuItem(UUID restaurantId, String name, BigDecimal price) {
        this(restaurantId, name, price, null);
    }

    public MenuItem(UUID restaurantId, String name, BigDecimal price, UUID categoryId) {
        this.categoryId = categoryId;
        if (price.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Цена должна быть больше 0");
        this.id = UUID.randomUUID();
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.isAvailable = true;
    }

    public MenuItem(UUID id, UUID restaurantId, String name, BigDecimal price, boolean isAvailable, UUID categoryId) {
        this.id = id;
        this.categoryId = categoryId;
        this.restaurantId = restaurantId;
        this.name = name;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    public UUID getId() { return id; }
    public UUID getCategoryId() { return categoryId; }
    public UUID getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }

    public void markOutOfStock() { this.isAvailable = false; }
}