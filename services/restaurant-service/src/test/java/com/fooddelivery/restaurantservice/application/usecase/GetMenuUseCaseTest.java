package com.fooddelivery.restaurantservice.application.usecase;

import com.fooddelivery.restaurantservice.application.port.MenuCache;
import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class GetMenuUseCaseTest {
    private final RestaurantRepository repository = mock(RestaurantRepository.class);
    private final MenuCache cache = mock(MenuCache.class);
    private final GetMenuUseCase useCase = new GetMenuUseCase(repository, cache);
    private final UUID restaurantId = UUID.randomUUID();
    private final List<MenuItem> menu = List.of(new MenuItem(restaurantId, "Pizza", BigDecimal.TEN));

    @Test
    void readsCachedMenuWithoutQueryingDatabase() {
        when(cache.get(restaurantId)).thenReturn(Optional.of(menu));
        assertEquals(menu, useCase.execute(restaurantId));
        verifyNoInteractions(repository);
    }

    @Test
    void fillsCacheFromDatabaseOnMiss() {
        when(cache.get(restaurantId)).thenReturn(Optional.empty());
        when(repository.findMenuByRestaurantId(restaurantId)).thenReturn(menu);
        assertEquals(menu, useCase.execute(restaurantId));
        verify(cache).put(restaurantId, menu);
    }
}
