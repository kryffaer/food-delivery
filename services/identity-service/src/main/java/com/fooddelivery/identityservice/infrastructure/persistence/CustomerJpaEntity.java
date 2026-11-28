package com.fooddelivery.identityservice.infrastructure.persistence;

import com.fooddelivery.identityservice.domain.model.Customer;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "customers")
public class CustomerJpaEntity {
    @Id
    private UUID id;
    @jakarta.persistence.Column(nullable = false, unique = true)
    private String email;
    private String phone;
    private String passwordHash;
    private String fullName;
    private String status;
    private LocalDateTime createdAt;

    // Пустой конструктор обязателен для JPA
    public CustomerJpaEntity() {}

    // Конструктор из доменной модели в сущность БД
    public CustomerJpaEntity(Customer customer) {
        this.id = customer.getId();
        this.email = customer.getEmail();
        this.phone = customer.getPhone();
        this.passwordHash = customer.getPasswordHash();
        this.fullName = customer.getFullName();
        this.status = customer.getStatus();
        this.createdAt = customer.getCreatedAt();
    }

    // Метод для обратного преобразования из БД в домен
    public Customer toDomain() {
        return new Customer(id, email, phone, passwordHash, fullName, status, createdAt);
    }

    // Геттеры (нужны JPA)
    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}