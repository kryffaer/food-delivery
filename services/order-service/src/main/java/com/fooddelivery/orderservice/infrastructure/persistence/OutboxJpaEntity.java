package com.fooddelivery.orderservice.infrastructure.persistence;

import com.fooddelivery.orderservice.domain.model.OutboxEvent;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbox")
public class OutboxJpaEntity {
    @Id
    private UUID id;
    private String aggregateType;
    private UUID aggregateId;
    private String eventType;
    private String payload;
    private String status;
    private LocalDateTime createdAt;

    public OutboxJpaEntity() {}

    public OutboxJpaEntity(OutboxEvent domain) {
        this.id = domain.getId();
        this.aggregateType = domain.getAggregateType();
        this.aggregateId = domain.getAggregateId();
        this.eventType = domain.getEventType();
        this.payload = domain.getPayload();
        this.status = domain.getStatus();
        this.createdAt = domain.getCreatedAt();
    }

    public OutboxEvent toDomain() {
        return new OutboxEvent(id, aggregateType, aggregateId, eventType, payload, status, createdAt);
    }

    // Геттеры
    public UUID getId() { return id; }
    public String getAggregateType() { return aggregateType; }
    public UUID getAggregateId() { return aggregateId; }
    public String getEventType() { return eventType; }
    public String getPayload() { return payload; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}