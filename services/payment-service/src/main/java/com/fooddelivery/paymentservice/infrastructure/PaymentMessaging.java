package com.fooddelivery.paymentservice.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.payment.PaymentDecided;
import com.fooddelivery.contracts.payment.PaymentRequested;
import com.fooddelivery.paymentservice.application.AuthorizePayment;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PaymentMessaging {
    private static final Logger LOG = LoggerFactory.getLogger(PaymentMessaging.class);
    private final AuthorizePayment authorize;
    private final ObjectMapper json;
    private final JdbcTemplate jdbc;
    private final KafkaTemplate<String, String> kafka;

    public PaymentMessaging(AuthorizePayment authorize, ObjectMapper json, JdbcTemplate jdbc,
                            KafkaTemplate<String, String> kafka) {
        this.authorize = authorize;
        this.json = json;
        this.jdbc = jdbc;
        this.kafka = kafka;
    }

    @KafkaListener(topics = PaymentRequested.TOPIC, groupId = "payments")
    public void receive(String payload) throws JsonProcessingException {
        PaymentRequested request = json.readValue(payload, PaymentRequested.class);
        authorize.execute(request.orderId(), request.customerId(), request.amount());
    }

    @Scheduled(fixedDelay = 1000)
    public void relay() {
        var events = jdbc.query("""
                select order_id, payload from payment_outbox where sent_at is null
                order by created_at limit 20
                """, (rs, row) -> new Pending(rs.getObject("order_id", UUID.class), rs.getString("payload")));
        for (Pending event : events) {
            try {
                kafka.send(PaymentDecided.TOPIC, event.orderId().toString(), event.payload()).get(10, TimeUnit.SECONDS);
                jdbc.update("update payment_outbox set sent_at = now() where order_id = ?", event.orderId());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                LOG.warn("Could not publish payment result for {}", event.orderId(), e);
            }
        }
    }

    private record Pending(UUID orderId, String payload) {}
}
