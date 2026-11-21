package com.fooddelivery.identityservice.application.usecase;

import com.fooddelivery.identityservice.application.port.TokenProvider;
import com.fooddelivery.identityservice.domain.model.Customer;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;

public class LoginCustomerUseCase {
    private final CustomerRepository customerRepository;
    private final TokenProvider tokenProvider;

    public LoginCustomerUseCase(CustomerRepository customerRepository, TokenProvider tokenProvider) {
        this.customerRepository = customerRepository;
        this.tokenProvider = tokenProvider;
    }

    public String execute(String email, String password) {
        Customer customer = customerRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        // Временно простая проверка (позже заменим на BCrypt)
        String expectedHash = "HASH_" + password;
        if (!customer.getPasswordHash().equals(expectedHash)) {
            throw new RuntimeException("Неверный пароль");
        }

        return tokenProvider.generateToken(customer);
    }
}