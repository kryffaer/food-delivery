package com.fooddelivery.identityservice.infrastructure.security;

import com.fooddelivery.identityservice.application.port.TokenProvider;
import com.fooddelivery.identityservice.domain.model.Customer;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider implements TokenProvider {

    // Секретный ключ (в реальном проекте должен быть в переменных окружения)
    private final SecretKey key = Keys.hmacShaKeyFor("super_secret_key_for_food_delivery_project_12345".getBytes());

    @Override
    public String generateToken(Customer customer) {
        return Jwts.builder()
                .subject(customer.getId().toString())
                .claim("email", customer.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 86400000)) // 24 часа
                .signWith(key)
                .compact();
    }
}