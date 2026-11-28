package com.fooddelivery.identityservice.infrastructure.config;

import com.fooddelivery.identityservice.application.port.TokenProvider;
import com.fooddelivery.identityservice.application.usecase.LoginCustomerUseCase;
import com.fooddelivery.identityservice.application.usecase.RegisterCustomerUseCase;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fooddelivery.identityservice.application.port.Passwords;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class UseCaseConfig {

    @Bean
    public Passwords passwords() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return new Passwords() {
            public String encode(String password) { return encoder.encode(password); }
            public boolean matches(String password, String hash) { return encoder.matches(password, hash); }
        };
    }

    @Bean
    public RegisterCustomerUseCase registerCustomerUseCase(CustomerRepository customerRepository, Passwords passwords) {
        return new RegisterCustomerUseCase(customerRepository, passwords);
    }

    @Bean
    public LoginCustomerUseCase loginCustomerUseCase(CustomerRepository customerRepository, TokenProvider tokenProvider, Passwords passwords) {
        return new LoginCustomerUseCase(customerRepository, tokenProvider, passwords);
    }
}