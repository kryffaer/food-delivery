package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

public class QuoteMenu {
    private final RestaurantRepository repository;

    public QuoteMenu(RestaurantRepository repository) {
        this.repository = repository;
    }

    public BigDecimal execute(UUID restaurantId, Map<UUID, Integer> quantities) {
        if (quantities.isEmpty() || quantities.size() > 50
                || quantities.values().stream().anyMatch(quantity -> quantity < 1 || quantity > 99)) {
            throw new IllegalArgumentException("Invalid order lines");
        }
        repository.findById(restaurantId).filter(restaurant -> "OPEN".equals(restaurant.getStatus()))
                .orElseThrow(() -> new IllegalArgumentException("Restaurant does not accept orders"));
        Map<UUID, MenuItem> menu = repository.findMenuByRestaurantId(restaurantId).stream()
                .filter(MenuItem::isAvailable).collect(Collectors.toMap(MenuItem::getId, Function.identity()));
        BigDecimal total = BigDecimal.ZERO;
        for (var line : quantities.entrySet()) {
            MenuItem item = menu.get(line.getKey());
            if (item == null) {
                throw new IllegalArgumentException("Menu item unavailable");
            }
            total = total.add(item.getPrice().multiply(BigDecimal.valueOf(line.getValue())));
        }
        return total;
    }
}
