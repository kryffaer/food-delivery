package com.fooddelivery.orderservice.application.port;

import com.fooddelivery.orderservice.domain.model.Order;

public interface OrderCheckout {
    Order saveWithPaymentRequest(Order order);
}
