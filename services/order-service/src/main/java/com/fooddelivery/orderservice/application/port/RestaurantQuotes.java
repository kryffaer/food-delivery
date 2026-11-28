package com.fooddelivery.orderservice.application.port;

import com.fooddelivery.orderservice.domain.model.OrderLine;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface RestaurantQuotes {
    BigDecimal quote(UUID restaurantId, List<OrderLine> lines);
}
