package com.fooddelivery.restaurantservice.infrastructure.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.restaurantservice.application.port.MenuCache;
import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class MenuCacheService implements MenuCache {
    private static final Logger LOG = LoggerFactory.getLogger(MenuCacheService.class);
    private final StringRedisTemplate redis;
    private final ObjectMapper json;

    public MenuCacheService(StringRedisTemplate redis, ObjectMapper json) {
        this.redis = redis;
        this.json = json;
    }

    @Override
    public Optional<List<MenuItem>> get(UUID restaurantId) {
        try {
            String value = redis.opsForValue().get(key(restaurantId));
            if (value != null) {
                List<CachedItem> menu = json.readValue(value, new TypeReference<>() {});
                return Optional.of(menu.stream().map(item -> item.toDomain(restaurantId)).toList());
            }
        } catch (DataAccessException | JsonProcessingException e) {
            LOG.warn("Could not read menu cache for {}", restaurantId, e);
        }
        return Optional.empty();
    }

    @Override
    public void put(UUID restaurantId, List<MenuItem> items) {
        var cached = items.stream().map(CachedItem::fromDomain).toList();
        try {
            redis.opsForValue().set(key(restaurantId), json.writeValueAsString(cached), Duration.ofMinutes(10));
        } catch (DataAccessException | JsonProcessingException e) {
            LOG.warn("Could not fill menu cache for {}", restaurantId, e);
        }
    }

    @Override
    public void evict(UUID restaurantId) {
        try {
            redis.delete(key(restaurantId));
        } catch (DataAccessException e) {
            LOG.warn("Could not invalidate menu cache for {}", restaurantId, e);
        }
    }

    private String key(UUID restaurantId) {
        return "menu:v3:" + restaurantId;
    }

    private record CachedItem(UUID id, UUID categoryId, String name, java.math.BigDecimal price, boolean available) {
        static CachedItem fromDomain(MenuItem item) {
            return new CachedItem(item.getId(), item.getCategoryId(), item.getName(), item.getPrice(), item.isAvailable());
        }

        MenuItem toDomain(UUID restaurantId) {
            return new MenuItem(id, restaurantId, name, price, available, categoryId);
        }
    }
}
