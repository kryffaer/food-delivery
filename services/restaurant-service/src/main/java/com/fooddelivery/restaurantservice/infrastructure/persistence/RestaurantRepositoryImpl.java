package com.fooddelivery.restaurantservice.infrastructure.persistence;

import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RestaurantRepositoryImpl implements RestaurantRepository {

    private final SpringDataRestaurantRepository restaurantRepo;
    private final SpringDataMenuItemRepository menuItemRepo;

    public RestaurantRepositoryImpl(SpringDataRestaurantRepository restaurantRepo, SpringDataMenuItemRepository menuItemRepo) {
        this.restaurantRepo = restaurantRepo;
        this.menuItemRepo = menuItemRepo;
    }

    @Override
    public Restaurant save(Restaurant restaurant) {
        RestaurantJpaEntity entity = new RestaurantJpaEntity(restaurant);
        return restaurantRepo.save(entity).toDomain();
    }

    @Override
    public Optional<Restaurant> findById(UUID id) {
        return restaurantRepo.findById(id).map(RestaurantJpaEntity::toDomain);
    }

    @Override
    public List<Restaurant> findAll() {
        return restaurantRepo.findAll().stream()
                .map(RestaurantJpaEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public MenuItem saveMenuItem(MenuItem menuItem) {
        MenuItemJpaEntity entity = new MenuItemJpaEntity(menuItem);
        return menuItemRepo.save(entity).toDomain();
    }

    @Override
    public List<MenuItem> findMenuByRestaurantId(UUID restaurantId) {
        return menuItemRepo.findByRestaurantId(restaurantId).stream()
                .map(MenuItemJpaEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MenuItem> findMenuItemById(UUID id) {
        return menuItemRepo.findById(id).map(MenuItemJpaEntity::toDomain);
    }
}