package com.fooddelivery.identityservice.infrastructure.persistence;

import com.fooddelivery.identityservice.domain.model.Customer;
import com.fooddelivery.identityservice.domain.repository.CustomerRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component // Говорим Spring, что это бин
public class CustomerRepositoryImpl implements CustomerRepository {

    private final SpringDataCustomerRepository jpaRepository;

    public CustomerRepositoryImpl(SpringDataCustomerRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Customer save(Customer customer) {
        CustomerJpaEntity entity = new CustomerJpaEntity(customer);
        CustomerJpaEntity savedEntity = jpaRepository.save(entity);
        return savedEntity.toDomain();
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return jpaRepository.findById(id).map(CustomerJpaEntity::toDomain);
    }

    @Override
    public Optional<Customer> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(CustomerJpaEntity::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }
}