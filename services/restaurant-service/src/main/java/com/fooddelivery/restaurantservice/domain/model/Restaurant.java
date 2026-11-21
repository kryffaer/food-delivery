package com.fooddelivery.restaurantservice.domain.model;

import java.util.UUID;

public class Restaurant {
    private UUID id;
    private String name;
    private String address;
    private String status; // OPEN, CLOSED

    public Restaurant(String name, String address) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Название не может быть пустым");
        this.id = UUID.randomUUID();
        this.name = name;
        this.address = address;
        this.status = "OPEN";
    }

    public Restaurant(UUID id, String name, String address, String status) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.status = status;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }

    public void close() { this.status = "CLOSED"; }
}