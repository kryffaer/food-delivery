package com.fooddelivery.restaurantservice.infrastructure.persistence;

import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "restaurants")
public class RestaurantJpaEntity {
    @Id
    private UUID id;
    private String name;
    private String address;
    private String status;

    public RestaurantJpaEntity() {}

    public RestaurantJpaEntity(Restaurant domain) {
        this.id = domain.getId();
        this.name = domain.getName();
        this.address = domain.getAddress();
        this.status = domain.getStatus();
    }

    public Restaurant toDomain() {
        return new Restaurant(id, name, address, status);
    }

    // Геттеры
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }
}