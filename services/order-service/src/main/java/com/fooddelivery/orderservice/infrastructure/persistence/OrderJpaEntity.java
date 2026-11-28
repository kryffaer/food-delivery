package com.fooddelivery.orderservice.infrastructure.persistence;

import com.fooddelivery.orderservice.domain.model.Order;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.Column;
import java.util.ArrayList;
import java.util.List;
import com.fooddelivery.orderservice.domain.model.OrderLine;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderJpaEntity {
    @Id
    private UUID id;
    private UUID customerId;
    private UUID restaurantId;
    @Column(precision = 18, scale = 2)
    private BigDecimal totalAmount;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_lines")
    private List<Line> lines = new ArrayList<>();
    private String status;

    public OrderJpaEntity() {}

    public OrderJpaEntity(Order domain) {
        this.id = domain.getId();
        this.customerId = domain.getCustomerId();
        this.restaurantId = domain.getRestaurantId();
        this.totalAmount = domain.getTotalAmount();
        this.status = domain.getStatus();
        domain.getLines().forEach(line -> lines.add(new Line(line.itemId(), line.quantity())));
    }

    public Order toDomain() {
        return new Order(id, customerId, restaurantId, totalAmount, status, lines.stream().map(line -> new OrderLine(line.itemId, line.quantity)).toList());
    }

    @Embeddable
    static class Line {
        private UUID itemId;
        private int quantity;

        protected Line() {}

        Line(UUID itemId, int quantity) {
            this.itemId = itemId;
            this.quantity = quantity;
        }
    }

    // Геттеры
    public UUID getId() { return id; }
    public UUID getCustomerId() { return customerId; }
    public UUID getRestaurantId() { return restaurantId; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
}