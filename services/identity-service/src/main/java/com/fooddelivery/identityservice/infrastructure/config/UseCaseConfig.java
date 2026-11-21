package com.fooddelivery.identityservice.infrastructure.config;

import com.fooddelivery.identityservice.application.port.TokenProvider;
import com.fooddelivery.identityservice.application.usecase.LoginCustomerUseCase;
import com.fooddelivery.identityservice.application.usecase.RegisterCustomerUseCase;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public RegisterCustomerUseCase registerCustomerUseCase(CustomerRepository customerRepository) {
        return new RegisterCustomerUseCase(customerRepository);
    }

    @Bean
    public LoginCustomerUseCase loginCustomerUseCase(CustomerRepository customerRepository, TokenProvider tokenProvider) {
        return new LoginCustomerUseCase(customerRepository, tokenProvider);
    }
}