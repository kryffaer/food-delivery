package com.fooddelivery.restaurantservice.domain.model;

import java.util.UUID;

public class Restaurant {
    private UUID id;
    private UUID ownerId;
    private String name;
    private String address;
    private String status; // OPEN, CLOSED

    public Restaurant(UUID ownerId, String name, String address) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название не может быть пустым");
        this.id = UUID.randomUUID();
        this.ownerId = java.util.Objects.requireNonNull(ownerId);
        this.name = name;
        this.address = address;
        this.status = "OPEN";
    }

    public Restaurant(UUID id, UUID ownerId, String name, String address, String status) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.address = address;
        this.status = status;
    }

    public UUID getOwnerId() { return ownerId; }
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }

    public void close() { this.status = "CLOSED"; }
}