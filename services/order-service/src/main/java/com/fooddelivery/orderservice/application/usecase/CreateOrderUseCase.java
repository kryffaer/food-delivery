package com.fooddelivery.orderservice.application.usecase;

import com.fooddelivery.orderservice.application.port.OrderCheckout;
import com.fooddelivery.orderservice.application.port.RestaurantQuotes;
import com.fooddelivery.orderservice.domain.model.Order;

import com.fooddelivery.orderservice.domain.model.OrderLine;
import java.util.List;
import java.util.UUID;

public class CreateOrderUseCase {
    private final OrderCheckout checkout;
    private final RestaurantQuotes restaurants;

    public CreateOrderUseCase(OrderCheckout checkout, RestaurantQuotes restaurants) {
        this.checkout = checkout;
        this.restaurants = restaurants;
    }

    public Order execute(UUID customerId, UUID restaurantId, List<OrderLine> lines) {
        Order.validateLines(lines);
        var amount = restaurants.quote(restaurantId, lines);
        Order order = new Order(customerId, restaurantId, amount, lines);
        return checkout.saveWithPaymentRequest(order);
    }
}
