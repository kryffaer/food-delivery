package com.fooddelivery.paymentservice.infrastructure;

import com.fooddelivery.paymentservice.application.AuthorizePayment;
import com.fooddelivery.paymentservice.application.PaymentStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentConfig {
    @Bean
    AuthorizePayment authorizePayment(PaymentStore store) {
        return new AuthorizePayment(store);
    }
}
