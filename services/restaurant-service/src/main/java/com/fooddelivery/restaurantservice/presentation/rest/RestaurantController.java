package com.fooddelivery.restaurantservice.presentation.rest;

import com.fooddelivery.restaurantservice.application.usecase.AddMenuItemUseCase;
import com.fooddelivery.restaurantservice.application.usecase.CreateRestaurantUseCase;
import com.fooddelivery.restaurantservice.application.usecase.GetMenuUseCase;
import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restaurants")
public class RestaurantController {

    private final CreateRestaurantUseCase createRestaurantUseCase;
    private final AddMenuItemUseCase addMenuItemUseCase;
    private final GetMenuUseCase getMenuUseCase;

    public RestaurantController(CreateRestaurantUseCase createRestaurantUseCase,
                                AddMenuItemUseCase addMenuItemUseCase,
                                GetMenuUseCase getMenuUseCase) {
        this.createRestaurantUseCase = createRestaurantUseCase;
        this.addMenuItemUseCase = addMenuItemUseCase;
        this.getMenuUseCase = getMenuUseCase;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> request) {
        try {
            Restaurant restaurant = createRestaurantUseCase.execute(request.get("name"), request.get("address"));
            return ResponseEntity.ok(Map.of("id", restaurant.getId().toString(), "name", restaurant.getName()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{restaurantId}/menu")
    public ResponseEntity<?> addMenuItem(@PathVariable UUID restaurantId, @RequestBody Map<String, String> request) {
        try {
            BigDecimal price = new BigDecimal(request.get("price"));
            var item = addMenuItemUseCase.execute(restaurantId, request.get("name"), price);
            return ResponseEntity.ok(Map.of("id", item.getId().toString(), "name", item.getName()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{restaurantId}/menu")
    public ResponseEntity<?> getMenu(@PathVariable UUID restaurantId) {
        try {
            String menuJson = getMenuUseCase.execute(restaurantId);
            return ResponseEntity.ok(menuJson);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}