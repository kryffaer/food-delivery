package com.fooddelivery.paymentservice.application;

import com.fooddelivery.paymentservice.domain.Payment;
import java.util.Optional;
import java.util.UUID;

public interface PaymentStore {
    void recordWithResult(Payment payment);
    Optional<Payment> findByOrderAndCustomer(UUID orderId, UUID customerId);
}
