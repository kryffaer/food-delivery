package com.fooddelivery.restaurantservice.infrastructure.persistence;

import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "menu_items")
public class MenuItemJpaEntity {
    @Id
    private UUID id;
    private UUID restaurantId;
    private UUID categoryId;
    private String name;
    private BigDecimal price;
    private boolean isAvailable;

    public MenuItemJpaEntity() {}

    public MenuItemJpaEntity(MenuItem domain) {
        this.id = domain.getId();
        this.restaurantId = domain.getRestaurantId();
        this.categoryId = domain.getCategoryId();
        this.name = domain.getName();
        this.price = domain.getPrice();
        this.isAvailable = domain.isAvailable();
    }

    public MenuItem toDomain() {
        return new MenuItem(id, restaurantId, name, price, isAvailable, categoryId);
    }

    // Геттеры
    public UUID getId() { return id; }
    public UUID getRestaurantId() { return restaurantId; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }
}