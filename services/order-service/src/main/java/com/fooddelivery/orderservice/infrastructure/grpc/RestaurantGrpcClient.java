package com.fooddelivery.orderservice.infrastructure.grpc;

import com.fooddelivery.grpc.restaurant.QuoteLine;
import com.fooddelivery.grpc.restaurant.QuoteRequest;
import com.fooddelivery.grpc.restaurant.RestaurantServiceGrpc;
import com.fooddelivery.orderservice.application.port.CatalogUnavailableException;
import com.fooddelivery.orderservice.application.port.RestaurantQuotes;
import com.fooddelivery.orderservice.domain.model.OrderLine;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class RestaurantGrpcClient implements RestaurantQuotes {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(RestaurantGrpcClient.class);
    @GrpcClient("restaurant-service")
    private RestaurantServiceGrpc.RestaurantServiceBlockingStub restaurantStub;

    @Override
    public BigDecimal quote(UUID restaurantId, List<OrderLine> lines) {
        var request = QuoteRequest.newBuilder().setRestaurantId(restaurantId.toString());
        lines.forEach(line -> request.addLines(QuoteLine.newBuilder()
                .setItemId(line.itemId().toString()).setQuantity(line.quantity())));
        try {
            var response = restaurantStub.withDeadlineAfter(8, TimeUnit.SECONDS).quoteMenu(request.build());
            return new BigDecimal(response.getTotalAmount());
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.INVALID_ARGUMENT) {
                throw new IllegalArgumentException(e.getStatus().getDescription(), e);
            }
            LOG.warn("Catalog quote failed for restaurant {}: {}", restaurantId, e.getStatus());
            throw new CatalogUnavailableException(e);
        }
    }
}
