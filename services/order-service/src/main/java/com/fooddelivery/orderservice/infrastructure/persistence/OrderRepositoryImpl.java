package com.fooddelivery.orderservice.infrastructure.persistence;

import com.fooddelivery.orderservice.domain.model.Order;
import com.fooddelivery.orderservice.domain.repository.OrderRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.fooddelivery.orderservice.application.port.OrderCheckout;
import com.fooddelivery.contracts.payment.PaymentRequested;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;

@Component
public class OrderRepositoryImpl implements OrderRepository, OrderCheckout {

    private final SpringDataOrderRepository orderRepo;
    private final SpringDataOutboxRepository outboxRepo;

    private final ObjectMapper json;

    public OrderRepositoryImpl(SpringDataOrderRepository orderRepo, SpringDataOutboxRepository outboxRepo,
                               ObjectMapper json) {
        this.orderRepo = orderRepo;
        this.outboxRepo = outboxRepo;
        this.json = json;
    }

    @Override
    public Order save(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity(order);
        return orderRepo.save(entity).toDomain();
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return orderRepo.findById(id).map(OrderJpaEntity::toDomain);
    }

    @Override
    @Transactional
    public Order saveWithPaymentRequest(Order order) {
        var request = new PaymentRequested(order.getId(), order.getCustomerId(), order.getTotalAmount());
        try {
            var event = new OutboxEvent("Order", order.getId(), PaymentRequested.TOPIC, json.writeValueAsString(request));
            Order saved = save(order);
            outboxRepo.save(new OutboxJpaEntity(event));
            return saved;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot create payment request", e);
        }
    }

    @Transactional
    public void recordPaymentDecision(UUID orderId, boolean approved) {
        var order = orderRepo.lockById(orderId).orElseThrow(() -> new IllegalArgumentException("Unknown order")).toDomain();
        if (order.recordPaymentDecision(approved)) {
            save(order);
        }
    }
}