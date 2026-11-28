package com.fooddelivery.orderservice.infrastructure.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.payment.PaymentDecided;
import com.fooddelivery.orderservice.infrastructure.persistence.OrderRepositoryImpl;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentDecisionListener {
    private final OrderRepositoryImpl orders;
    private final ObjectMapper json;

    public PaymentDecisionListener(OrderRepositoryImpl orders, ObjectMapper json) {
        this.orders = orders;
        this.json = json;
    }

    @KafkaListener(topics = PaymentDecided.TOPIC, groupId = "orders")
    public void receive(String payload) throws JsonProcessingException {
        PaymentDecided decision = json.readValue(payload, PaymentDecided.class);
        orders.recordPaymentDecision(decision.orderId(), decision.approved());
    }
}
