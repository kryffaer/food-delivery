package com.fooddelivery.restaurantservice.application.port;

import com.fooddelivery.restaurantservice.domain.model.MenuCategory;
import java.util.List;
import java.util.UUID;

public interface MenuCategoryStore {
    boolean insert(MenuCategory category);
    List<MenuCategory> list(UUID restaurantId);
}
