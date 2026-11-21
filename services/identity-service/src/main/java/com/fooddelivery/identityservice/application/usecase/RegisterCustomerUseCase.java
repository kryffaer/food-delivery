package com.fooddelivery.identityservice.application.usecase;

import com.fooddelivery.identityservice.domain.model.Customer;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;

public class RegisterCustomerUseCase {
    private final CustomerRepository customerRepository;

    public RegisterCustomerUseCase(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer execute(String email, String phone, String password, String fullName) {
        if (customerRepository.existsByEmail(email)) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }

        // Временно хэшируем пароль простым способом (позже заменим на BCrypt)
        String passwordHash = "HASH_" + password;

        Customer customer = new Customer(email, phone, passwordHash, fullName);
        return customerRepository.save(customer);
    }
}