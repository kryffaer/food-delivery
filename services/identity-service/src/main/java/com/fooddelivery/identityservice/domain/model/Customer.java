package com.fooddelivery.identityservice.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Customer {
    private UUID id;
    private String email;
    private String phone;
    private String passwordHash;
    private String fullName;
    private String status; // ACTIVE, BLOCKED
    private LocalDateTime createdAt;

    // Конструктор для создания нового клиента
    public Customer(String email, String phone, String passwordHash, String fullName) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Некорректный email");
        }
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Телефон не может быть пустым");
        }
        this.id = UUID.randomUUID();
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }

    // Конструктор для восстановления из базы данных
    public Customer(UUID id, String email, String phone, String passwordHash, String fullName, String status, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Геттеры (чтобы получать значения)
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void block() {
        this.status = "BLOCKED";
    }
}