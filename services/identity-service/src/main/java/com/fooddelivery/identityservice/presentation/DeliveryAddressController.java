package com.fooddelivery.identityservice.presentation;

import com.fooddelivery.identityservice.application.DeliveryAddressStore;
import com.fooddelivery.identityservice.domain.model.DeliveryAddress;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/addresses")
public class DeliveryAddressController {
    private final DeliveryAddressStore store;

    public DeliveryAddressController(DeliveryAddressStore store) {
        this.store = store;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryAddress create(@AuthenticationPrincipal Jwt jwt, @RequestBody Request request) {
        try {
            var entry = DeliveryAddress.create(UUID.fromString(jwt.getSubject()), request.label(), request.address());
            store.insert(entry);
            return entry;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @GetMapping
    public List<DeliveryAddress> list(@AuthenticationPrincipal Jwt jwt) {
        return store.list(UUID.fromString(jwt.getSubject()));
    }

    public record Request(String label, String address) {}
}
