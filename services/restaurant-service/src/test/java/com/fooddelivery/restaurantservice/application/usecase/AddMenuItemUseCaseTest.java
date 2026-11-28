package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.application.port.MenuCache;
import com.fooddelivery.restaurantservice.application.port.MenuCategoryStore;
import com.fooddelivery.restaurantservice.domain.model.Restaurant;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AddMenuItemUseCaseTest {
    private final RestaurantRepository repository = mock(RestaurantRepository.class);
    private final MenuCache cache = mock(MenuCache.class);
    private final MenuCategoryStore categories = mock(MenuCategoryStore.class);
    private final AddMenuItemUseCase add = new AddMenuItemUseCase(repository, cache, categories);
    private final UUID owner = UUID.randomUUID();
    private final Restaurant restaurant = new Restaurant(owner, "Cafe", "Main street");

    @Test
    void invalidatesCachedMenuAfterSaving() {
        when(repository.findById(restaurant.getId())).thenReturn(Optional.of(restaurant));
        when(repository.saveMenuItem(any())).thenAnswer(invocation -> invocation.getArgument(0));
        assertTrue(add.execute(owner, restaurant.getId(), "Tea", BigDecimal.TEN, null).isPresent());
        var effects = inOrder(repository, cache);
        effects.verify(repository).saveMenuItem(any());
        effects.verify(cache).evict(restaurant.getId());
    }

    @Test
    void preventsChangesByAnotherCustomer() {
        when(repository.findById(restaurant.getId())).thenReturn(Optional.of(restaurant));
        assertTrue(add.execute(UUID.randomUUID(), restaurant.getId(), "Tea", BigDecimal.TEN, null).isEmpty());
        verify(repository, never()).saveMenuItem(any());
        verifyNoInteractions(cache, categories);
    }
}
