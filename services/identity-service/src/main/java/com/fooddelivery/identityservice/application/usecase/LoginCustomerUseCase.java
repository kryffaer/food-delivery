package com.fooddelivery.identityservice.application.usecase;

import com.fooddelivery.identityservice.application.port.TokenProvider;
import com.fooddelivery.identityservice.domain.model.Customer;
import com.fooddelivery.identityservice.application.port.Passwords;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;

public class LoginCustomerUseCase {
    private final Passwords passwords;
    private final CustomerRepository customerRepository;
    private final TokenProvider tokenProvider;

    public LoginCustomerUseCase(CustomerRepository customerRepository, TokenProvider tokenProvider, Passwords passwords) {
        this.customerRepository = customerRepository;
        this.passwords = passwords;
        this.tokenProvider = tokenProvider;
    }

    public String execute(String email, String password) {
        Customer customer = customerRepository.findByEmail(email.strip().toLowerCase(java.util.Locale.ROOT))
                .orElseThrow(InvalidCredentials::new);

        if (password == null || !passwords.matches(password, customer.getPasswordHash())) {
            throw new InvalidCredentials();
        }

        return tokenProvider.generateToken(customer);
    }

    public static class InvalidCredentials extends RuntimeException {}
}
