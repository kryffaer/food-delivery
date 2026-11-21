package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import com.fooddelivery.restaurantservice.infrastructure.cache.MenuCacheService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

public class GetMenuUseCase {
    private final RestaurantRepository repository;
    private final MenuCacheService cacheService;
    private final ObjectMapper objectMapper;

    public GetMenuUseCase(RestaurantRepository repository, MenuCacheService cacheService, ObjectMapper objectMapper) {
        this.repository = repository;
        this.cacheService = cacheService;
        this.objectMapper = objectMapper;
    }

    public String execute(UUID restaurantId) throws JsonProcessingException {
        String cacheKey = restaurantId.toString();
        String cached = cacheService.getCachedMenu(cacheKey);

        if (cached != null) {
            System.out.println("--- ВОЗВРАТ ИЗ КЕША (REDIS) ---");
            return cached;
        }

        List<MenuItem> menu = repository.findMenuByRestaurantId(restaurantId);
        String json = objectMapper.writeValueAsString(menu);
        cacheService.cacheMenu(cacheKey, json);

        System.out.println("--- ВОЗВРАТ ИЗ БАЗЫ ДАННЫХ (POSTGRESQL) ---");
        return json;
    }
}