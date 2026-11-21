package com.fooddelivery.orderservice.infrastructure.grpc;

import com.fooddelivery.grpc.restaurant.RestaurantRequest;
import com.fooddelivery.grpc.restaurant.RestaurantResponse;
import com.fooddelivery.grpc.restaurant.RestaurantServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Component;

@Component
public class RestaurantGrpcClient {

    @GrpcClient("restaurant-service")
    private RestaurantServiceGrpc.RestaurantServiceBlockingStub restaurantStub;

    public RestaurantResponse checkRestaurant(String restaurantId) {
        RestaurantRequest request = RestaurantRequest.newBuilder()
                .setRestaurantId(restaurantId)
                .build();
        return restaurantStub.getRestaurantStatus(request);
    }
}