package com.fooddelivery.identityservice.application;

import com.fooddelivery.identityservice.domain.model.DeliveryAddress;
import java.util.List;
import java.util.UUID;

public interface DeliveryAddressStore {
    void insert(DeliveryAddress value);
    List<DeliveryAddress> list(UUID customerId);
}
