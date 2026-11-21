package com.fooddelivery.orderservice.presentation.rest;

import com.fooddelivery.orderservice.application.usecase.CreateOrderUseCase;
import com.fooddelivery.orderservice.domain.model.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;

    public OrderController(CreateOrderUseCase createOrderUseCase) {
        this.createOrderUseCase = createOrderUseCase;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Map<String, String> request) {
        try {
            UUID customerId = UUID.fromString(request.get("customerId"));
            UUID restaurantId = UUID.fromString(request.get("restaurantId"));
            BigDecimal amount = new BigDecimal(request.get("totalAmount"));

            Order order = createOrderUseCase.execute(customerId, restaurantId, amount);
            return ResponseEntity.ok(Map.of("id", order.getId().toString(), "status", order.getStatus()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}