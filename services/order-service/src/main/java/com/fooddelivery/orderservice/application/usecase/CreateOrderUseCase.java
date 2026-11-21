package com.fooddelivery.orderservice.application.usecase;

import com.fooddelivery.grpc.restaurant.RestaurantResponse;
import com.fooddelivery.orderservice.domain.model.Order;
import com.fooddelivery.orderservice.domain.model.OutboxEvent;
import com.fooddelivery.orderservice.domain.repository.OrderRepository;
import com.fooddelivery.orderservice.infrastructure.grpc.RestaurantGrpcClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

public class CreateOrderUseCase {
    private final OrderRepository repository;
    private final ObjectMapper objectMapper;
    private final RestaurantGrpcClient restaurantGrpcClient;

    public CreateOrderUseCase(OrderRepository repository, ObjectMapper objectMapper, RestaurantGrpcClient restaurantGrpcClient) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.restaurantGrpcClient = restaurantGrpcClient;
    }

    @Transactional
    public Order execute(UUID customerId, UUID restaurantId, BigDecimal totalAmount) throws Exception {
        Order order = new Order(customerId, restaurantId, totalAmount);

        // ШАГ 1: gRPC-вызов ресторана
        try {
            RestaurantResponse restaurant = restaurantGrpcClient.checkRestaurant(restaurantId.toString());
            if (!restaurant.getExists() || !restaurant.getStatus().equals("OPEN")) {
                order.cancel();
                repository.save(order);
                throw new RuntimeException("Ресторан не найден или закрыт. Заказ отменен.");
            }
        } catch (Exception e) {
            order.cancel();
            repository.save(order);
            throw new RuntimeException("Ошибка связи с рестораном. Заказ отменен. " + e.getMessage());
        }

        // ШАГ 2: Сымитируем успешную оплату
        order.markPaid();
        Order savedOrder = repository.save(order);

        // ШАГ 3: Записываем в Outbox
        String payload = objectMapper.writeValueAsString(savedOrder);
        OutboxEvent outboxEvent = new OutboxEvent("Order", savedOrder.getId(), "OrderPaid", payload);
        repository.saveOutboxEvent(outboxEvent);

        return savedOrder;
    }
}