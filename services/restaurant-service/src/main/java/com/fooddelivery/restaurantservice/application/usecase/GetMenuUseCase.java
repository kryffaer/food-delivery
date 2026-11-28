package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.application.port.MenuCache;
import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import java.util.List;
import java.util.UUID;

public class GetMenuUseCase {
    private final RestaurantRepository repository;
    private final MenuCache cache;

    public GetMenuUseCase(RestaurantRepository repository, MenuCache cache) {
        this.repository = repository;
        this.cache = cache;
    }

    public List<MenuItem> execute(UUID restaurantId) {
        return cache.get(restaurantId).orElseGet(() -> {
            List<MenuItem> menu = repository.findMenuByRestaurantId(restaurantId);
            cache.put(restaurantId, menu);
            return menu;
        });
    }
}
