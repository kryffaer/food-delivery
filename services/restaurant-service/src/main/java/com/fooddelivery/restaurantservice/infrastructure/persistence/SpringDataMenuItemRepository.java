package com.fooddelivery.restaurantservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SpringDataMenuItemRepository extends JpaRepository<com.fooddelivery.restaurantservice.infrastructure.persistence.MenuItemJpaEntity, UUID> {
    List<com.fooddelivery.restaurantservice.infrastructure.persistence.MenuItemJpaEntity> findByRestaurantId(UUID restaurantId);
}