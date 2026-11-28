package com.fooddelivery.paymentservice.application;

import com.fooddelivery.paymentservice.domain.Refund;
import java.util.Optional;
import java.util.UUID;

public interface RefundStore {
    Optional<Refund> refundApprovedPayment(UUID orderId, UUID customerId);
}
