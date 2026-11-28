package com.fooddelivery.restaurantservice.application.port;

import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuCache {
    Optional<List<MenuItem>> get(UUID restaurantId);
    void put(UUID restaurantId, List<MenuItem> items);
    void evict(UUID restaurantId);
}
