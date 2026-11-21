package com.fooddelivery.orderservice.infrastructure.persistence;

import com.fooddelivery.orderservice.domain.model.Order;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderJpaEntity {
    @Id
    private UUID id;
    private UUID customerId;
    private UUID restaurantId;
    private BigDecimal totalAmount;
    private String status;

    public OrderJpaEntity() {}

    public OrderJpaEntity(Order domain) {
        this.id = domain.getId();
        this.customerId = domain.getCustomerId();
        this.restaurantId = domain.getRestaurantId();
        this.totalAmount = domain.getTotalAmount();
        this.status = domain.getStatus();
    }

    public Order toDomain() {
        return new Order(id, customerId, restaurantId, totalAmount, status);
    }

    // Геттеры
    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public UUID getRestaurantId() { return restaurantId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
}