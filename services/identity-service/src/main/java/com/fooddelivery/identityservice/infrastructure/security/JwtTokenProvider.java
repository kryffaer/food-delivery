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

    private final SecretKey key;

    public JwtTokenProvider(@org.springframework.beans.factory.annotation.Value("${app.jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes");
        }
        this.key = new javax.crypto.spec.SecretKeySpec(bytes, "HmacSHA256");
    }

    @Override
    public String generateToken(Customer customer) {
        return Jwts.builder()
                .issuer("food-delivery")
                .subject(customer.getId().toString())
                .claim("email", customer.getEmail())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000)) // 1 часа
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }
}