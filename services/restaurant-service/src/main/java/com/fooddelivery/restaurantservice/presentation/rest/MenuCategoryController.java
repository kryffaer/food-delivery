package com.fooddelivery.restaurantservice.presentation.rest;

import com.fooddelivery.restaurantservice.application.port.MenuCategoryStore;
import com.fooddelivery.restaurantservice.domain.model.MenuCategory;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/restaurants/{restaurantId}/categories")
public class MenuCategoryController {
    private final MenuCategoryStore categories;
    private final RestaurantRepository restaurants;

    public MenuCategoryController(MenuCategoryStore categories, RestaurantRepository restaurants) {
        this.categories = categories;
        this.restaurants = restaurants;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuCategory create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID restaurantId,
                               @RequestBody Request request) {
        restaurants.findById(restaurantId).filter(restaurant -> jwt.getSubject().equals(String.valueOf(restaurant.getOwnerId())))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        MenuCategory category;
        try {
            category = MenuCategory.create(restaurantId, request.name());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
        if (!categories.insert(category)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category name already exists");
        }
        return category;
    }

    @GetMapping
    public List<MenuCategory> list(@PathVariable UUID restaurantId) {
        return categories.list(restaurantId);
    }

    public record Request(String name) {}
}
