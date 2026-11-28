package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.application.port.MenuCache;
import com.fooddelivery.restaurantservice.application.port.MenuCategoryStore;
import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public class AddMenuItemUseCase {
    private final RestaurantRepository repository;
    private final MenuCache cache;

    private final MenuCategoryStore categories;

    public AddMenuItemUseCase(RestaurantRepository repository, MenuCache cache, MenuCategoryStore categories) {
        this.categories = categories;
        this.repository = repository;
        this.cache = cache;
    }

    public Optional<MenuItem> execute(UUID ownerId, UUID restaurantId, String name, BigDecimal price, UUID categoryId) {
        return repository.findById(restaurantId)
                .filter(restaurant -> ownerId.equals(restaurant.getOwnerId()))
                .map(restaurant -> {
                    if (categoryId != null && categories.list(restaurantId).stream()
                            .noneMatch(category -> category.id().equals(categoryId))) {
                        return null;
                    }
                    MenuItem item = repository.saveMenuItem(new MenuItem(restaurantId, name, price, categoryId));
                    cache.evict(restaurantId);
                    return item;
                });
    }
}
