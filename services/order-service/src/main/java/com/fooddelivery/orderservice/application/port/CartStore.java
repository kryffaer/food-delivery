package com.fooddelivery.orderservice.application.port;

import com.fooddelivery.orderservice.domain.model.Cart;
import java.util.Optional;
import java.util.UUID;

public interface CartStore {
    void save(Cart cart);
    Optional<Cart> find(UUID customerId);
}
