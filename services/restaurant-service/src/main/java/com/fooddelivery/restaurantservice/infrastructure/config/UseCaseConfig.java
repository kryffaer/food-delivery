package com.fooddelivery.restaurantservice.infrastructure.config;

import com.fooddelivery.restaurantservice.application.usecase.AddMenuItemUseCase;
import com.fooddelivery.restaurantservice.application.usecase.CreateRestaurantUseCase;
import com.fooddelivery.restaurantservice.application.usecase.GetMenuUseCase;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import com.fooddelivery.restaurantservice.infrastructure.cache.MenuCacheService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateRestaurantUseCase createRestaurantUseCase(RestaurantRepository repository) {
        return new CreateRestaurantUseCase(repository);
    }

    @Bean
    public AddMenuItemUseCase addMenuItemUseCase(RestaurantRepository repository) {
        return new AddMenuItemUseCase(repository);
    }

    @Bean
    public GetMenuUseCase getMenuUseCase(RestaurantRepository repository, MenuCacheService cacheService, ObjectMapper objectMapper) {
        return new GetMenuUseCase(repository, cacheService, objectMapper);
    }
}