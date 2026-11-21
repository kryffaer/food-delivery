package com.fooddelivery.orderservice.infrastructure.messaging;

import com.fooddelivery.orderservice.domain.model.OutboxEvent;
import com.fooddelivery.orderservice.infrastructure.persistence.OutboxJpaEntity;
import com.fooddelivery.orderservice.infrastructure.persistence.SpringDataOutboxRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OutboxRelay {

    private final SpringDataOutboxRepository outboxRepo;
    private final KafkaEventPublisher publisher;

    public OutboxRelay(SpringDataOutboxRepository outboxRepo, KafkaEventPublisher publisher) {
        this.outboxRepo = outboxRepo;
        this.publisher = publisher;
    }

    // Запускается каждую секунду
    @Scheduled(fixedDelay = 1000)
    public void relayEvents() {
        List<OutboxJpaEntity> pendingEvents = outboxRepo.findByStatus("PENDING");

        for (OutboxJpaEntity entity : pendingEvents) {
            try {
                // Отправляем событие в Kafka
                publisher.publish("order-events", entity.getAggregateId().toString(), entity.getPayload());

                // Меняем статус на SENT и сохраняем
                OutboxEvent domain = entity.toDomain();
                domain.markAsSent();
                outboxRepo.save(new OutboxJpaEntity(domain));

                System.out.println("--- OUTBOX: Событие отправлено в Kafka: " + entity.getEventType());
            } catch (Exception e) {
                System.err.println("Ошибка отправки события: " + e.getMessage());
            }
        }
    }
}