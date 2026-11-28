package com.fooddelivery.restaurantservice.presentation.rest;

import com.fooddelivery.restaurantservice.application.usecase.AddMenuItemUseCase;
import com.fooddelivery.restaurantservice.application.usecase.CreateRestaurantUseCase;
import com.fooddelivery.restaurantservice.application.usecase.GetMenuUseCase;
import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/restaurants")
public class RestaurantController {
    private final CreateRestaurantUseCase createRestaurant;
    private final AddMenuItemUseCase addMenuItem;
    private final GetMenuUseCase getMenu;

    public RestaurantController(CreateRestaurantUseCase createRestaurant, AddMenuItemUseCase addMenuItem,
                                GetMenuUseCase getMenu) {
        this.createRestaurant = createRestaurant;
        this.addMenuItem = addMenuItem;
        this.getMenu = getMenu;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Restaurant create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RestaurantRequest request) {
        return createRestaurant.execute(UUID.fromString(jwt.getSubject()), request.name(), request.address());
    }

    @PostMapping("/{restaurantId}/menu")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem addMenuItem(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID restaurantId,
                                @Valid @RequestBody MenuRequest request) {
        return addMenuItem.execute(UUID.fromString(jwt.getSubject()), restaurantId, request.name(), request.price(), request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{restaurantId}/menu")
    public List<MenuItem> getMenu(@PathVariable UUID restaurantId) {
        return getMenu.execute(restaurantId);
    }

    public record RestaurantRequest(@NotBlank @Size(max = 255) String name,
                                    @NotBlank @Size(max = 255) String address) {}

    public record MenuRequest(@NotBlank @Size(max = 255) String name,
                              @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal price, UUID categoryId) {}
}
