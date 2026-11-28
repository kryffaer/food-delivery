package com.fooddelivery.restaurantservice.infrastructure.grpc;

import com.fooddelivery.grpc.restaurant.RestaurantRequest;
import com.fooddelivery.grpc.restaurant.RestaurantResponse;
import com.fooddelivery.grpc.restaurant.RestaurantServiceGrpc;
import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import io.grpc.stub.StreamObserver;
import io.grpc.Status;
import com.fooddelivery.grpc.restaurant.QuoteRequest;
import com.fooddelivery.grpc.restaurant.QuoteResponse;
import com.fooddelivery.restaurantservice.application.usecase.QuoteMenu;
import java.util.HashMap;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Optional;
import java.util.UUID;

@GrpcService
public class RestaurantGrpcService extends RestaurantServiceGrpc.RestaurantServiceImplBase {

    private final RestaurantRepository repository;

    private final QuoteMenu quote;

    public RestaurantGrpcService(RestaurantRepository repository, QuoteMenu quote) {
        this.quote = quote;
        this.repository = repository;
    }

    @Override
    public void quoteMenu(QuoteRequest request, StreamObserver<QuoteResponse> response) {
        try {
            if (request.getLinesCount() > 50) {
                throw new IllegalArgumentException("Too many order lines");
            }
            var quantities = new HashMap<UUID, Integer>();
            for (var line : request.getLinesList()) {
                if (quantities.putIfAbsent(UUID.fromString(line.getItemId()), line.getQuantity()) != null) {
                    throw new IllegalArgumentException("Duplicate order line");
                }
            }
            var amount = quote.execute(UUID.fromString(request.getRestaurantId()), quantities);
            response.onNext(QuoteResponse.newBuilder().setTotalAmount(amount.toPlainString()).build());
            response.onCompleted();
        } catch (IllegalArgumentException e) {
            response.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        }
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