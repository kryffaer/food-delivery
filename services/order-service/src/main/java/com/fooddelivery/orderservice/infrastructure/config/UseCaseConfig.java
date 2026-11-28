package com.fooddelivery.orderservice.infrastructure.config;

import com.fooddelivery.orderservice.application.port.OrderCheckout;
import com.fooddelivery.orderservice.application.port.RestaurantQuotes;
import com.fooddelivery.orderservice.application.usecase.CreateOrderUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {
    @Bean
    CreateOrderUseCase createOrderUseCase(OrderCheckout checkout, RestaurantQuotes restaurants) {
        return new CreateOrderUseCase(checkout, restaurants);
    }
}
