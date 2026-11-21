package com.fooddelivery.identityservice.application.port;

import com.fooddelivery.identityservice.domain.model.Customer;

public interface TokenProvider {
    String generateToken(Customer customer);
}