package com.fooddelivery.restaurantservice.infrastructure.persistence;

import com.fooddelivery.restaurantservice.application.port.MenuCategoryStore;
import com.fooddelivery.restaurantservice.domain.model.MenuCategory;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PostgresMenuCategoryStore implements MenuCategoryStore {
    private final JdbcTemplate jdbc;

    public PostgresMenuCategoryStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean insert(MenuCategory category) {
        return jdbc.update("""
                insert into menu_categories(id, restaurant_id, name) values (?, ?, ?)
                on conflict (restaurant_id, name) do nothing
                """, category.id(), category.restaurantId(), category.name()) == 1;
    }

    @Override
    public List<MenuCategory> list(UUID restaurantId) {
        return jdbc.query("select id, name from menu_categories where restaurant_id = ? order by name",
                (row, index) -> new MenuCategory(row.getObject("id", UUID.class), restaurantId,
                        row.getString("name")), restaurantId);
    }
}
