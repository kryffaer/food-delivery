package com.fooddelivery.restaurantservice.application.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fooddelivery.restaurantservice.domain.model.MenuItem;
import com.fooddelivery.restaurantservice.domain.repository.RestaurantRepository;
import com.fooddelivery.restaurantservice.infrastructure.cache.MenuCacheService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetMenuUseCaseTest {

    @Mock
    private RestaurantRepository repository;
    @Mock
    private MenuCacheService cacheService;
    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private GetMenuUseCase useCase;

    @Test
    void shouldReturnFromCacheIfExists() throws Exception {
        UUID restaurantId = UUID.randomUUID();
        when(cacheService.getCachedMenu(restaurantId.toString())).thenReturn("[{\"name\":\"Pizza\"}]");

        String result = useCase.execute(restaurantId);

        assertEquals("[{\"name\":\"Pizza\"}]", result);
        verify(repository, never()).findMenuByRestaurantId(any()); // В базу не ходили
    }

    @Test
    void shouldFetchFromDbAndCacheIfEmpty() throws Exception {
        UUID restaurantId = UUID.randomUUID();
        when(cacheService.getCachedMenu(anyString())).thenReturn(null);
        when(repository.findMenuByRestaurantId(restaurantId)).thenReturn(List.of(new MenuItem(restaurantId, "Pizza", BigDecimal.TEN)));
        when(objectMapper.writeValueAsString(any())).thenReturn("json");

        String result = useCase.execute(restaurantId);

        assertEquals("json", result);
        verify(cacheService, times(1)).cacheMenu(anyString(), anyString()); // Закешировали
    }
}