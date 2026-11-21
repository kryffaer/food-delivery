package com.fooddelivery.restaurantservice.infrastructure.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class MenuCacheService {
    private final StringRedisTemplate redisTemplate;

    public MenuCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void cacheMenu(String restaurantId, String jsonMenu) {
        redisTemplate.opsForValue().set("menu:" + restaurantId, jsonMenu, Duration.ofMinutes(10));
    }

    public String getCachedMenu(String restaurantId) {
        return redisTemplate.opsForValue().get("menu:" + restaurantId);
    }

    public void evictMenu(String restaurantId) {
        redisTemplate.delete("menu:" + restaurantId);
    }
}