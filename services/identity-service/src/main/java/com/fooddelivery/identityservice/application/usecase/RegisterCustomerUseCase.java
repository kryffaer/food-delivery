package com.fooddelivery.identityservice.application.usecase;

import com.fooddelivery.identityservice.domain.model.Customer;
import com.fooddelivery.identityservice.application.port.Passwords;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;

public class RegisterCustomerUseCase {
    private final Passwords passwords;
    private final CustomerRepository customerRepository;

    public RegisterCustomerUseCase(CustomerRepository customerRepository, Passwords passwords) {
        this.customerRepository = customerRepository;
        this.passwords = passwords;
    }

    public Customer execute(String email, String phone, String password, String fullName) {
        email = email.strip().toLowerCase(java.util.Locale.ROOT);
        if (customerRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegistered();
        }

        if (password == null || password.isBlank()
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Invalid password length");
        }
        String passwordHash = passwords.encode(password);

        Customer customer = new Customer(email, phone, passwordHash, fullName);
        return customerRepository.save(customer);
    }

    public static class EmailAlreadyRegistered extends RuntimeException {}
}
