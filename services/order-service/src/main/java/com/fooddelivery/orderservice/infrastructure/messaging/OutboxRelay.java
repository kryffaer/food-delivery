package com.fooddelivery.orderservice.infrastructure.messaging;

import com.fooddelivery.orderservice.infrastructure.persistence.OutboxEvent;
import com.fooddelivery.orderservice.infrastructure.persistence.OutboxJpaEntity;
import com.fooddelivery.orderservice.infrastructure.persistence.SpringDataOutboxRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.fooddelivery.contracts.payment.PaymentRequested;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Component
public class OutboxRelay {
    private static final Logger LOG = LoggerFactory.getLogger(OutboxRelay.class);

    private final SpringDataOutboxRepository outboxRepo;
    private final KafkaEventPublisher publisher;

    public OutboxRelay(SpringDataOutboxRepository outboxRepo, KafkaEventPublisher publisher) {
        this.outboxRepo = outboxRepo;
        this.publisher = publisher;
    }

    // Запускается каждую секунду
    @Scheduled(fixedDelay = 1000)
    public void relayEvents() {
        List<OutboxJpaEntity> pendingEvents = outboxRepo.findTop20ByStatusAndEventTypeOrderByCreatedAtAsc("PENDING", PaymentRequested.TOPIC);

        for (OutboxJpaEntity entity : pendingEvents) {
            try {
                // Отправляем событие в Kafka
                publisher.publish(PaymentRequested.TOPIC, entity.getAggregateId().toString(), entity.getPayload());

                // Меняем статус на SENT и сохраняем
                OutboxEvent domain = entity.toDomain();
                domain.markAsSent();
                outboxRepo.save(new OutboxJpaEntity(domain));

                LOG.debug("--- OUTBOX: Событие отправлено в Kafka: " + entity.getEventType());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                LOG.warn("Could not publish order event {}", entity.getId(), e);
            }
        }
    }
}