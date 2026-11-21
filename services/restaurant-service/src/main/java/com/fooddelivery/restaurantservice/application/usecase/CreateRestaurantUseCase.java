package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;

public class CreateRestaurantUseCase {
    private final RestaurantRepository repository;

    public CreateRestaurantUseCase(RestaurantRepository repository) {
        this.repository = repository;
    }

    public Restaurant execute(String name, String address) {
        Restaurant restaurant = new Restaurant(name, address);
        return repository.save(restaurant);
    }
}