package com.fooddelivery.restaurantservice.domain.repository;

import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.model.Restaurant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepository {
    Restaurant save(Restaurant restaurant);
    Optional<Restaurant> findById(UUID id);
    List<Restaurant> findAll();

    MenuItem saveMenuItem(MenuItem menuItem);
    List<MenuItem> findMenuByRestaurantId(UUID restaurantId);
    Optional<MenuItem> findMenuItemById(UUID id);
}