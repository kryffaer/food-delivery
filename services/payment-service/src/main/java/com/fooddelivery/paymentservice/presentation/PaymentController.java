package com.fooddelivery.paymentservice.presentation;

import com.fooddelivery.paymentservice.application.PaymentStore;
import com.fooddelivery.paymentservice.application.RefundStore;
import com.fooddelivery.paymentservice.domain.Refund;
import com.fooddelivery.paymentservice.domain.Payment;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentStore store;

    private final RefundStore refunds;

    public PaymentController(PaymentStore store, RefundStore refunds) {
        this.refunds = refunds;
        this.store = store;
    }

    @PutMapping("/{orderId}/refund")
    public Refund refund(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID orderId) {
        return refunds.refundApprovedPayment(orderId, UUID.fromString(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{orderId}")
    public Payment get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID orderId) {
        return store.findByOrderAndCustomer(orderId, UUID.fromString(jwt.getSubject()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
