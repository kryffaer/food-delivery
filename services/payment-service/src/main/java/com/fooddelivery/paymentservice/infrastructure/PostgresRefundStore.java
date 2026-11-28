package com.fooddelivery.paymentservice.infrastructure;

import com.fooddelivery.paymentservice.application.RefundStore;
import com.fooddelivery.paymentservice.domain.Refund;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PostgresRefundStore implements RefundStore {
    private final JdbcTemplate jdbc;

    public PostgresRefundStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public Optional<Refund> refundApprovedPayment(UUID orderId, UUID customerId) {
        jdbc.update("""
                insert into refunds(order_id, amount)
                select order_id, amount from payments where order_id = ? and customer_id = ? and approved
                on conflict (order_id) do nothing
                """, orderId, customerId);
        return jdbc.query("""
                select r.amount, r.created_at from refunds r
                join payments p using (order_id) where r.order_id = ? and p.customer_id = ?
                """, (row, index) -> new Refund(orderId, row.getBigDecimal("amount"),
                row.getObject("created_at", OffsetDateTime.class)), orderId, customerId).stream().findFirst();
    }
}
