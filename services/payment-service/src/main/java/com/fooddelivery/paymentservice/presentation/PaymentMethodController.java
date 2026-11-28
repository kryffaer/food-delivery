package com.fooddelivery.paymentservice.presentation;

import com.fooddelivery.paymentservice.application.PaymentMethodStore;
import com.fooddelivery.paymentservice.domain.PaymentMethod;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/payment-methods")
public class PaymentMethodController {
    private final PaymentMethodStore store;

    public PaymentMethodController(PaymentMethodStore store) {
        this.store = store;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentMethod create(@AuthenticationPrincipal Jwt jwt, @RequestBody Request request) {
        try {
            var entry = PaymentMethod.create(UUID.fromString(jwt.getSubject()), request.label(), request.provider());
            store.insert(entry);
            return entry;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping
    public List<PaymentMethod> list(@AuthenticationPrincipal Jwt jwt) {
        return store.list(UUID.fromString(jwt.getSubject()));
    }

    public record Request(String label, String provider) {}
}
