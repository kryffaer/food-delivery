package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;

import java.math.BigDecimal;
import java.util.UUID;

public class AddMenuItemUseCase {
    private final RestaurantRepository repository;

    public AddMenuItemUseCase(RestaurantRepository repository) {
        this.repository = repository;
    }

    public MenuItem execute(UUID restaurantId, String name, BigDecimal price) {
        repository.findById(restaurantId).orElseThrow(() -> new RuntimeException("Ресторан не найден"));
        MenuItem item = new MenuItem(restaurantId, name, price);
        return repository.saveMenuItem(item);
    }
}