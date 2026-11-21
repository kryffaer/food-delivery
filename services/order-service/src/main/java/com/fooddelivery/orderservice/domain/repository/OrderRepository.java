package com.fooddelivery.orderservice.domain.repository;

import com.fooddelivery.orderservice.domain.model.Order;
import com.fooddelivery.orderservice.domain.model.OutboxEvent;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);

    // Для Outbox
    void saveOutboxEvent(OutboxEvent event);
}