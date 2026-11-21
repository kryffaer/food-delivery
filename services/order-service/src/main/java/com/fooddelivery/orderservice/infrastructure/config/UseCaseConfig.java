package com.fooddelivery.orderservice.infrastructure.config;

import com.fooddelivery.orderservice.application.usecase.CreateOrderUseCase;
import com.fooddelivery.orderservice.domain.repository.OrderRepository;
import com.fooddelivery.orderservice.infrastructure.grpc.RestaurantGrpcClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateOrderUseCase createOrderUseCase(OrderRepository repository, ObjectMapper objectMapper, RestaurantGrpcClient restaurantGrpcClient) {
        return new CreateOrderUseCase(repository, objectMapper, restaurantGrpcClient);
    }
}