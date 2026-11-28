package com.fooddelivery.paymentservice.application;

import com.fooddelivery.paymentservice.domain.PaymentMethod;
import java.util.List;
import java.util.UUID;

public interface PaymentMethodStore {
    void insert(PaymentMethod value);
    List<PaymentMethod> list(UUID customerId);
}
