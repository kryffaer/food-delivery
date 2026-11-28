package com.fooddelivery.paymentservice.infrastructure.persistence;

import com.fooddelivery.paymentservice.application.PaymentMethodStore;
import com.fooddelivery.paymentservice.domain.PaymentMethod;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresPaymentMethodStore implements PaymentMethodStore {
    private final JdbcTemplate jdbc;

    public PostgresPaymentMethodStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(PaymentMethod value) {
        jdbc.update("insert into payment_methods(id, customer_id, label, provider) values (?, ?, ?, ?)",
                value.id(), value.customerId(), value.label(), value.provider());
    }

    @Override
    public List<PaymentMethod> list(UUID customerId) {
        return jdbc.query("select id, label, provider from payment_methods where customer_id = ? order by label, id",
                (row, index) -> new PaymentMethod(row.getObject("id", UUID.class), customerId,
                        row.getString("label"), row.getString("provider")), customerId);
    }
}
