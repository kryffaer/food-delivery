package com.fooddelivery.orderservice.presentation.rest;

import com.fooddelivery.orderservice.application.usecase.CreateOrderUseCase;
import com.fooddelivery.orderservice.application.port.CartStore;
import com.fooddelivery.orderservice.domain.model.Cart;
import com.fooddelivery.orderservice.domain.model.Order;
import com.fooddelivery.orderservice.domain.repository.OrderRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import com.fooddelivery.orderservice.application.port.CatalogUnavailableException;
import com.fooddelivery.orderservice.domain.model.OrderLine;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final CreateOrderUseCase create;
    private final OrderRepository orders;

    private final CartStore carts;

    public OrderController(CreateOrderUseCase create, OrderRepository orders, CartStore carts) {
        this.carts = carts;
        this.create = create;
        this.orders = orders;
    }

    @PostMapping
    public ResponseEntity<Order> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Request request) {
        return checkout(newCart(jwt, request));
    }

    @PutMapping("/cart")
    public Cart saveCart(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Request request) {
        Cart cart = newCart(jwt, request);
        carts.save(cart);
        return cart;
    }

    @GetMapping("/cart")
    public Cart getCart(@AuthenticationPrincipal Jwt jwt) {
        return carts.find(UUID.fromString(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/cart/checkout")
    public ResponseEntity<Order> checkoutCart(@AuthenticationPrincipal Jwt jwt) {
        return checkout(getCart(jwt));
    }

    private Cart newCart(Jwt jwt, Request request) {
        try {
            return new Cart(UUID.fromString(jwt.getSubject()), request.restaurantId(),
                    request.lines().stream().map(Line::toDomain).toList());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    private ResponseEntity<Order> checkout(Cart cart) {
        try {
            Order order = create.execute(cart.customerId(), cart.restaurantId(), cart.lines());
            return ResponseEntity.created(URI.create("/api/v1/orders/" + order.getId())).body(order);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (CatalogUnavailableException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Restaurant service unavailable", e);
        }
    }

    @GetMapping("/{id}")
    public Order get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return orders.findById(id).filter(order -> order.getCustomerId().equals(UUID.fromString(jwt.getSubject())))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public record Request(@NotNull UUID restaurantId,
                          @NotNull @Size(min = 1, max = 50) List<@NotNull @Valid Line> lines) {}

    public record Line(@NotNull UUID itemId, @Min(1) @Max(99) int quantity) {
        OrderLine toDomain() {
            return new OrderLine(itemId, quantity);
        }
    }
}
