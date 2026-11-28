package com.fooddelivery.orderservice.infrastructure.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.orderservice.application.port.CartStore;
import com.fooddelivery.orderservice.domain.model.Cart;
import com.fooddelivery.orderservice.domain.model.OrderLine;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresCartStore implements CartStore {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public PostgresCartStore(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public void save(Cart cart) {
        try {
            jdbc.update("""
                    insert into carts(customer_id, restaurant_id, lines) values (?, ?, cast(? as jsonb))
                    on conflict (customer_id) do update
                    set restaurant_id = excluded.restaurant_id, lines = excluded.lines
                    """, cart.customerId(), cart.restaurantId(), json.writeValueAsString(cart.lines()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize cart lines", e);
        }
    }

    @Override
    public Optional<Cart> find(UUID customerId) {
        return jdbc.query("select restaurant_id, lines from carts where customer_id = ?",
                (row, index) -> new Cart(customerId, row.getObject("restaurant_id", UUID.class),
                        readLines(row.getString("lines"))), customerId).stream().findFirst();
    }

    private List<OrderLine> readLines(String value) {
        try {
            return json.readValue(value, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot deserialize cart lines", e);
        }
    }
}
