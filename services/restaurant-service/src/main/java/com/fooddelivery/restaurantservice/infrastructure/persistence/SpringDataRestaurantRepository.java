package com.fooddelivery.restaurantservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SpringDataRestaurantRepository extends JpaRepository<com.fooddelivery.restaurantservice.infrastructure.persistence.RestaurantJpaEntity, UUID> {
}