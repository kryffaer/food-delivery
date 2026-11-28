package com.fooddelivery.identityservice.infrastructure.persistence;

import com.fooddelivery.identityservice.application.DeliveryAddressStore;
import com.fooddelivery.identityservice.domain.model.DeliveryAddress;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresDeliveryAddressStore implements DeliveryAddressStore {
    private final JdbcTemplate jdbc;

    public PostgresDeliveryAddressStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void insert(DeliveryAddress value) {
        jdbc.update("insert into delivery_addresses(id, customer_id, label, address) values (?, ?, ?, ?)",
                value.id(), value.customerId(), value.label(), value.address());
    }

    @Override
    public List<DeliveryAddress> list(UUID customerId) {
        return jdbc.query("select id, label, address from delivery_addresses where customer_id = ? order by label, id",
                (row, index) -> new DeliveryAddress(row.getObject("id", UUID.class), customerId,
                        row.getString("label"), row.getString("address")), customerId);
    }
}
