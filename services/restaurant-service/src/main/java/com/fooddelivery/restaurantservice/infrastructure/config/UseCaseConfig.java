package com.fooddelivery.restaurantservice.infrastructure.config;

import com.fooddelivery.restaurantservice.application.usecase.AddMenuItemUseCase;
import com.fooddelivery.restaurantservice.application.usecase.CreateRestaurantUseCase;
import com.fooddelivery.restaurantservice.application.usecase.GetMenuUseCase;
import com.fooddelivery.restaurantservice.application.usecase.QuoteMenu;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import com.fooddelivery.restaurantservice.application.port.MenuCache;
import com.fooddelivery.restaurantservice.application.port.MenuCategoryStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {
    @Bean
    QuoteMenu quoteMenu(RestaurantRepository repository) {
        return new QuoteMenu(repository);
    }


    @Bean
    public CreateRestaurantUseCase createRestaurantUseCase(RestaurantRepository repository) {
        return new CreateRestaurantUseCase(repository);
    }

    @Bean
    public AddMenuItemUseCase addMenuItemUseCase(RestaurantRepository repository, MenuCache cache, MenuCategoryStore categories) {
        return new AddMenuItemUseCase(repository, cache, categories);
    }

    @Bean
    public GetMenuUseCase getMenuUseCase(RestaurantRepository repository, MenuCache cache) {
        return new GetMenuUseCase(repository, cache);
    }
}