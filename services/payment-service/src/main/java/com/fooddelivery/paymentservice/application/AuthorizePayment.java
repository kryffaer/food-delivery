package com.fooddelivery.paymentservice.application;

import com.fooddelivery.paymentservice.domain.Payment;
import java.math.BigDecimal;
import java.util.UUID;

public class AuthorizePayment {
    private final PaymentStore store;

    public AuthorizePayment(PaymentStore store) {
        this.store = store;
    }

    public void execute(UUID orderId, UUID customerId, BigDecimal amount) {
        store.recordWithResult(Payment.authorize(orderId, customerId, amount));
    }
}
