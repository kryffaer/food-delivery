package com.fooddelivery.orderservice.application.usecase;

import com.fooddelivery.orderservice.application.port.OrderCheckout;
import com.fooddelivery.orderservice.application.port.RestaurantQuotes;
import com.fooddelivery.orderservice.domain.model.Order;
import com.fooddelivery.orderservice.domain.model.OrderLine;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreateOrderUseCaseTest {
    private final OrderCheckout checkout = mock(OrderCheckout.class);
    private final RestaurantQuotes catalog = mock(RestaurantQuotes.class);
    private final CreateOrderUseCase useCase = new CreateOrderUseCase(checkout, catalog);
    private final UUID customer = UUID.randomUUID();
    private final UUID restaurant = UUID.randomUUID();
    private final List<OrderLine> lines = List.of(new OrderLine(UUID.randomUUID(), 2));

    @Test
    void usesCatalogTotalAndStartsPending() {
        when(catalog.quote(restaurant, lines)).thenReturn(new BigDecimal("750.00"));
        when(checkout.saveWithPaymentRequest(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Order order = useCase.execute(customer, restaurant, lines);
        assertEquals(new BigDecimal("750.00"), order.getTotalAmount());
        assertEquals("PENDING_PAYMENT", order.getStatus());
        verify(checkout).saveWithPaymentRequest(order);
    }

    @Test
    void doesNotRequestPaymentForAnUnavailableItem() {
        when(catalog.quote(restaurant, lines)).thenThrow(new IllegalArgumentException());
        assertThrows(IllegalArgumentException.class, () -> useCase.execute(customer, restaurant, lines));
        verifyNoInteractions(checkout);
    }

    @Test
    void rejectionCancelsAndDuplicateOrConflictingResultsHaveNoEffect() {
        var order = new Order(customer, restaurant, BigDecimal.TEN, lines);
        assertTrue(order.recordPaymentDecision(false));
        assertFalse(order.recordPaymentDecision(true));
        assertEquals("CANCELLED", order.getStatus());
    }
}
