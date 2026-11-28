package com.fooddelivery.paymentservice.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.contracts.payment.PaymentDecided;
import com.fooddelivery.paymentservice.application.PaymentStore;
import com.fooddelivery.paymentservice.domain.Payment;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PostgresPaymentStore implements PaymentStore {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public PostgresPaymentStore(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    @Transactional
    public void recordWithResult(Payment payment) {
        int inserted = jdbc.update("""
                insert into payments (order_id, customer_id, amount, approved)
                values (?, ?, ?, ?) on conflict (order_id) do nothing
                """, payment.orderId(), payment.customerId(), payment.amount(), payment.approved());
        if (inserted == 0) {
            return;
        }

        try {
            String payload = json.writeValueAsString(new PaymentDecided(payment.orderId(), payment.approved()));
            jdbc.update("insert into payment_outbox (order_id, payload) values (?, ?)", payment.orderId(), payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot create payment result", e);
        }
    }

    @Override
    public Optional<Payment> findByOrderAndCustomer(UUID orderId, UUID customerId) {
        return jdbc.query("select amount, approved from payments where order_id = ? and customer_id = ?",
                (rs, row) -> new Payment(orderId, customerId, rs.getBigDecimal("amount"), rs.getBoolean("approved")),
                orderId, customerId).stream().findFirst();
    }
}
