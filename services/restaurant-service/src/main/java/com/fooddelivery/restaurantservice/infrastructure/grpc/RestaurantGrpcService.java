package com.fooddelivery.restaurantservice.infrastructure.grpc;

import com.fooddelivery.grpc.restaurant.RestaurantRequest;
import com.fooddelivery.grpc.restaurant.RestaurantResponse;
import com.fooddelivery.grpc.restaurant.RestaurantServiceGrpc;
import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Optional;
import java.util.UUID;

@GrpcService
public class RestaurantGrpcService extends RestaurantServiceGrpc.RestaurantServiceImplBase {

    private final RestaurantRepository repository;

    public RestaurantGrpcService(RestaurantRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getRestaurantStatus(RestaurantRequest request, StreamObserver<RestaurantResponse> responseObserver) {
        try {
            UUID restaurantId = UUID.fromString(request.getRestaurantId());
            Optional<Restaurant> restaurantOpt = repository.findById(restaurantId);

            RestaurantResponse response;
            if (restaurantOpt.isPresent()) {
                Restaurant restaurant = restaurantOpt.get();
                response = RestaurantResponse.newBuilder()
                        .setExists(true)
                        .setStatus(restaurant.getStatus())
                        .build();
            } else {
                response = RestaurantResponse.newBuilder()
                        .setExists(false)
                        .setStatus("NOT_FOUND")
                        .build();
            }

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}