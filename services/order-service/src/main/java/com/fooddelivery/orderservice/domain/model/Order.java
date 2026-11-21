package com.fooddelivery.orderservice.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Order {
    private UUID id;
    private UUID customerId;
    private UUID restaurantId;
    private BigDecimal totalAmount;
    private String status; // CREATED, PAID, CANCELLED

    public Order(UUID customerId, UUID restaurantId, BigDecimal totalAmount) {
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.totalAmount = totalAmount;
        this.status = "CREATED";
    }

    public Order(UUID id, UUID customerId, UUID restaurantId, BigDecimal totalAmount, String status) {
        this.id = id;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public UUID getRestaurantId() { return restaurantId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }

    public void markPaid() { this.status = "PAID"; }
    public void cancel() { this.status = "CANCELLED"; }
}