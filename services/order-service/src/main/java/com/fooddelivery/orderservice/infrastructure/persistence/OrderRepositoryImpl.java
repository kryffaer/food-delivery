package com.fooddelivery.orderservice.infrastructure.persistence;

import com.fooddelivery.orderservice.domain.model.Order;
import com.fooddelivery.orderservice.domain.model.OutboxEvent;
import com.fooddelivery.orderservice.domain.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class OrderRepositoryImpl implements OrderRepository {

    private final SpringDataOrderRepository orderRepo;
    private final SpringDataOutboxRepository outboxRepo;

    public OrderRepositoryImpl(SpringDataOrderRepository orderRepo, SpringDataOutboxRepository outboxRepo) {
        this.orderRepo = orderRepo;
        this.outboxRepo = outboxRepo;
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
    public void saveOutboxEvent(OutboxEvent event) {
        OutboxJpaEntity entity = new OutboxJpaEntity(event);
        outboxRepo.save(entity);
    }
}